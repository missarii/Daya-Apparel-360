package com.daya.erp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test_daya_erp;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
public class OrderToExportIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("token").asText();
    }

    @Test
    public void fullOrderToExportVerticalSlice() throws Exception {
        String adminToken = login("admin", "admin123");
        String warehouseToken = login("warehouse", "Daya@2024");
        String salesToken = login("sales", "sales@123");
        String procurementToken = login("procurement", "Daya@2024");

        // 0. Verify role-specific dashboards & item scopes return tailored payloads
        mockMvc.perform(get("/api/v1/reports/role-dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roleCode").value("ERP_ADMIN"))
                .andExpect(jsonPath("$.data.allowedModules", hasSize(10)));

        mockMvc.perform(get("/api/v1/reports/role-dashboard")
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roleCode").value("SALES_MANAGER"))
                .andExpect(jsonPath("$.data.allowedModules", not(hasItem("purchasing"))))
                .andExpect(jsonPath("$.data.roleItems[*].itemType", everyItem(equalTo("FINISHED_GOOD"))));

        mockMvc.perform(get("/api/v1/reports/role-dashboard")
                        .header("Authorization", "Bearer " + procurementToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roleCode").value("PROCUREMENT_OFFICER"))
                .andExpect(jsonPath("$.data.roleItems[*].itemType", everyItem(not(equalTo("FINISHED_GOOD")))));

        // Locate SO-2024-0001 dynamically
        MvcResult ordersRes = mockMvc.perform(get("/api/v1/sales-orders")
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode ordersNode = objectMapper.readTree(ordersRes.getResponse().getContentAsString()).path("data");
        long so1Id = -1;
        for (JsonNode o : ordersNode) {
            if ("SO-2024-0001".equals(o.path("orderNumber").asText())) {
                so1Id = o.path("id").asLong();
                break;
            }
        }
        if (so1Id <= 0) throw new AssertionError("SO-2024-0001 not found");

        // 1. RBAC Negative Test: Warehouse officer cannot approve PO or confirm sales order
        mockMvc.perform(post("/api/v1/sales-orders/" + so1Id + "/confirm")
                        .header("Authorization", "Bearer " + warehouseToken))
                .andExpect(status().isForbidden());

        // 2. Confirm SO-2024-0001 -> auto-generates 3,000 m fabric shortage requisition
        MvcResult confirmRes = mockMvc.perform(post("/api/v1/sales-orders/" + so1Id + "/confirm")
                        .header("Authorization", "Bearer " + salesToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.salesOrder.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.generatedRequisitions", hasSize(1)))
                .andExpect(jsonPath("$.data.generatedRequisitions[0].shortageQty").value(3000.0))
                .andReturn();
        long prId = objectMapper.readTree(confirmRes.getResponse().getContentAsString())
                .path("data").path("generatedRequisitions").get(0).path("id").asLong();

        // 3. Convert PR -> PO and Approve
        MvcResult poRes = mockMvc.perform(post("/api/v1/purchase-requisitions/" + prId + "/convert-to-po")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        long poId = objectMapper.readTree(poRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/purchase-orders/" + poId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // 4. Plan Production Order & verify pre-receipt 409 INSUFFICIENT_MATERIAL gate
        MvcResult prodRes = mockMvc.perform(post("/api/v1/production-orders")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salesOrderId\":" + so1Id + ",\"productionLine\":\"LINE-A1\",\"plannedQty\":10000}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode prodNode = objectMapper.readTree(prodRes.getResponse().getContentAsString()).path("data");
        long prodId = prodNode.path("id").asLong();

        mockMvc.perform(post("/api/v1/production-orders/" + prodId + "/release")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("INSUFFICIENT_MATERIAL"));

        // 5. Warehouse receives 3,000 m fabric
        mockMvc.perform(post("/api/v1/goods-receipts")
                        .header("Authorization", "Bearer " + warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"purchaseOrderId\":" + poId + ",\"warehouseId\":1,\"receivedQty\":3000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.purchaseOrder.status").value("RECEIVED"));

        // 6. Release production succeeds now
        mockMvc.perform(post("/api/v1/production-orders/" + prodId + "/release")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RELEASED"));

        // 7. Complete all 4 WIP operations
        for (JsonNode op : prodNode.path("operations")) {
            long opId = op.path("id").asLong();
            mockMvc.perform(post("/api/v1/production-orders/" + prodId + "/operations/" + opId + "/progress")
                            .header("Authorization", "Bearer " + adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"completedQty\":10000,\"rejectedQty\":0}"))
                    .andExpect(status().isOk());
        }

        // 8. Quality inspection (8/100 = 8.00% defect -> auto NCR)
        mockMvc.perform(post("/api/v1/quality-inspections")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productionOrderId\":" + prodId + ",\"stage\":\"SEWING\",\"inspectedQty\":100,\"defectiveQty\":8}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.inspection.defectRatePct").value(8.0))
                .andExpect(jsonPath("$.data.autoCreatedNcr.status").value("OPEN"));

        // 9. Calculate 6-bucket order costing -> $49,000 cost, $4.90/garment, $21,000 profit, 30.0% margin
        mockMvc.perform(post("/api/v1/costing/sales-orders/" + so1Id + "/calculate")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCost").value(49000.0))
                .andExpect(jsonPath("$.data.costPerGarment").value(4.9))
                .andExpect(jsonPath("$.data.grossProfit").value(21000.0))
                .andExpect(jsonPath("$.data.grossMarginPct").value(30.0));

        // 10. Book & Dispatch shipment -> SalesOrder COMPLETED
        MvcResult shpRes = mockMvc.perform(post("/api/v1/shipments")
                        .header("Authorization", "Bearer " + warehouseToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"salesOrderId\":" + so1Id + "}"))
                .andExpect(status().isCreated())
                .andReturn();
        long shpId = objectMapper.readTree(shpRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/shipments/" + shpId + "/dispatch")
                        .header("Authorization", "Bearer " + warehouseToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISPATCHED"))
                .andExpect(jsonPath("$.data.onTime").value(true));
    }
}
