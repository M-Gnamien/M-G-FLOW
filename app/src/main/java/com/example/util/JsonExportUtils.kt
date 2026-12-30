package com.example.util

import com.example.ui.model.MgFlowUiState
import org.json.JSONArray
import org.json.JSONObject

object JsonExportUtils {
    /**
     * Exporte l'état complet Room au format JSON compatible avec l'import de la PWA /pwa/.
     */
    fun exportUiStateToJson(state: MgFlowUiState): String {
        val root = JSONObject()

        val productions = JSONArray()
        state.productions.forEach { p ->
            productions.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("productName", p.productName)
                    put("batchCode", p.batchCode)
                    put("dateIso", p.dateIso)
                    put("shift", p.shift)
                    put("teamName", p.teamName)
                    put("producedQty", p.producedQty)
                    put("acceptedQty", p.acceptedQty)
                    put("rejectedQty", p.rejectedQty)
                    put("notes", p.notes)
                }
            )
        }
        root.put("productions", productions)

        val employees = JSONArray()
        state.employees.forEach { e ->
            employees.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("fullName", e.fullName)
                    put("role", e.role)
                    put("shift", e.shift)
                    put("teamName", e.teamName)
                    put("phone", e.phone)
                    put("isActive", e.isActive)
                    put("targetUnits", e.targetUnits)
                }
            )
        }
        root.put("employees", employees)

        val stockItems = JSONArray()
        state.stockItems.forEach { s ->
            stockItems.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("category", s.category)
                    put("unit", s.unit)
                    put("availableQty", s.availableQty)
                    put("minThreshold", s.minThreshold)
                    put("supplier", s.supplier)
                }
            )
        }
        root.put("stockItems", stockItems)

        val stockMovements = JSONArray()
        state.stockMovements.forEach { m ->
            stockMovements.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("stockItemId", m.stockItemId)
                    put("stockItemName", m.stockItemName)
                    put("type", m.type)
                    put("quantity", m.quantity)
                    put("unit", m.unit)
                    put("dateIso", m.dateIso)
                    put("reason", m.reason)
                }
            )
        }
        root.put("stockMovements", stockMovements)

        val incidents = JSONArray()
        state.incidents.forEach { i ->
            incidents.put(
                JSONObject().apply {
                    put("id", i.id)
                    put("title", i.title)
                    put("machineName", i.machineName)
                    put("category", i.category)
                    put("severity", i.severity)
                    put("status", i.status)
                    put("dateIso", i.dateIso)
                    put("downtimeMinutes", i.downtimeMinutes)
                    put("description", i.description)
                }
            )
        }
        root.put("incidents", incidents)

        return root.toString(2)
    }
}
