package com.example.data.local

import com.example.util.DateUtils

object SeedData {
    fun sampleProductions(): List<ProductionRecordEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            // Aujourd'hui (0)
            ProductionRecordEntity(
                productName = "Huile de Palme Raffinée 1L",
                batchCode = "LOT-HP-201",
                dateIso = DateUtils.offsetDaysIso(0),
                shift = "Matin",
                teamName = "Équipe Alpha",
                producedQty = 1250,
                acceptedQty = 1218,
                rejectedQty = 32,
                notes = "Cadence optimale sur ligne de raffinage 1.",
                createdAt = now - 10_000
            ),
            ProductionRecordEntity(
                productName = "Savon Ménager 400g",
                batchCode = "LOT-SM-114",
                dateIso = DateUtils.offsetDaysIso(0),
                shift = "Après-midi",
                teamName = "Équipe Bêta",
                producedQty = 980,
                acceptedQty = 945,
                rejectedQty = 35,
                notes = "Légère variation de coupe sur moule n°3.",
                createdAt = now - 20_000
            ),
            // Hier (-1)
            ProductionRecordEntity(
                productName = "Bouteilles Eau Minérale 1.5L",
                batchCode = "LOT-EM-309",
                dateIso = DateUtils.offsetDaysIso(-1),
                shift = "Matin",
                teamName = "Équipe Alpha",
                producedQty = 1800,
                acceptedQty = 1762,
                rejectedQty = 38,
                notes = "Contrôle qualité validé sans alerte.",
                createdAt = now - 86_400_000
            ),
            ProductionRecordEntity(
                productName = "Jus de Bissap 50cl",
                batchCode = "LOT-JB-087",
                dateIso = DateUtils.offsetDaysIso(-1),
                shift = "Après-midi",
                teamName = "Équipe Bêta",
                producedQty = 1120,
                acceptedQty = 1074,
                rejectedQty = 46,
                notes = "Pasteurisation conforme, 46 bouchons défectueux.",
                createdAt = now - 90_000_000
            ),
            // -2 jours
            ProductionRecordEntity(
                productName = "Farine de Manioc 5kg",
                batchCode = "LOT-FM-402",
                dateIso = DateUtils.offsetDaysIso(-2),
                shift = "Matin",
                teamName = "Équipe Gamma",
                producedQty = 860,
                acceptedQty = 838,
                rejectedQty = 22,
                notes = "Taux d'humidité contrôlé à 11,4%.",
                createdAt = now - 172_800_000
            ),
            ProductionRecordEntity(
                productName = "Huile de Palme Raffinée 1L",
                batchCode = "LOT-HP-198",
                dateIso = DateUtils.offsetDaysIso(-2),
                shift = "Nuit",
                teamName = "Équipe Gamma",
                producedQty = 940,
                acceptedQty = 889,
                rejectedQty = 51,
                notes = "Ralentissement dû à une baisse de tension.",
                createdAt = now - 180_000_000
            ),
            // -3 jours
            ProductionRecordEntity(
                productName = "Savon Ménager 400g",
                batchCode = "LOT-SM-109",
                dateIso = DateUtils.offsetDaysIso(-3),
                shift = "Matin",
                teamName = "Équipe Alpha",
                producedQty = 1320,
                acceptedQty = 1291,
                rejectedQty = 29,
                notes = "Excellente régularité de séchage.",
                createdAt = now - 259_200_000
            ),
            // -4 jours
            ProductionRecordEntity(
                productName = "Bouteilles Eau Minérale 1.5L",
                batchCode = "LOT-EM-301",
                dateIso = DateUtils.offsetDaysIso(-4),
                shift = "Après-midi",
                teamName = "Équipe Bêta",
                producedQty = 1640,
                acceptedQty = 1582,
                rejectedQty = 58,
                notes = "Ajustement étiqueteuse effectué à 15h30.",
                createdAt = now - 345_600_000
            ),
            // -5 jours
            ProductionRecordEntity(
                productName = "Jus de Bissap 50cl",
                batchCode = "LOT-JB-081",
                dateIso = DateUtils.offsetDaysIso(-5),
                shift = "Matin",
                teamName = "Équipe Alpha",
                producedQty = 1090,
                acceptedQty = 1066,
                rejectedQty = 24,
                notes = "Lot destiné à la distribution Abidjan Sud.",
                createdAt = now - 432_000_000
            ),
            // -6 jours
            ProductionRecordEntity(
                productName = "Farine de Manioc 5kg",
                batchCode = "LOT-FM-395",
                dateIso = DateUtils.offsetDaysIso(-6),
                shift = "Nuit",
                teamName = "Équipe Gamma",
                producedQty = 780,
                acceptedQty = 742,
                rejectedQty = 38,
                notes = "Maintenance préventive du tamis après poste.",
                createdAt = now - 518_400_000
            ),
            // -10 jours (pour rapport mensuel)
            ProductionRecordEntity(
                productName = "Huile de Palme Raffinée 1L",
                batchCode = "LOT-HP-184",
                dateIso = DateUtils.offsetDaysIso(-10),
                shift = "Matin",
                teamName = "Équipe Alpha",
                producedQty = 1480,
                acceptedQty = 1445,
                rejectedQty = 35,
                notes = "Production mensuelle haute cadence.",
                createdAt = now - 864_000_000
            ),
            // -14 jours (pour rapport mensuel)
            ProductionRecordEntity(
                productName = "Savon Ménager 400g",
                batchCode = "LOT-SM-096",
                dateIso = DateUtils.offsetDaysIso(-14),
                shift = "Après-midi",
                teamName = "Équipe Bêta",
                producedQty = 1150,
                acceptedQty = 1104,
                rejectedQty = 46,
                notes = "Vérification lot soude caustique effectuée.",
                createdAt = now - 1_209_600_000
            )
        )
    }

    fun sampleEmployees(): List<EmployeeEntity> = listOf(
        EmployeeEntity(
            fullName = "Kouassi Jean-Baptiste",
            role = "Chef de ligne",
            shift = "Matin",
            teamName = "Équipe Alpha",
            phone = "+225 07 45 12 88",
            isActive = true,
            targetUnits = 1500
        ),
        EmployeeEntity(
            fullName = "Aminata Diallo",
            role = "Contrôleur qualité",
            shift = "Matin",
            teamName = "Équipe Alpha",
            phone = "+221 77 321 44 10",
            isActive = true,
            targetUnits = 1400
        ),
        EmployeeEntity(
            fullName = "Ousmane Traoré",
            role = "Opérateur machine",
            shift = "Matin",
            teamName = "Équipe Alpha",
            phone = "+223 76 90 12 34",
            isActive = true,
            targetUnits = 1200
        ),
        EmployeeEntity(
            fullName = "Fatou Ndiaye",
            role = "Chef de ligne",
            shift = "Après-midi",
            teamName = "Équipe Bêta",
            phone = "+221 78 514 23 09",
            isActive = true,
            targetUnits = 1300
        ),
        EmployeeEntity(
            fullName = "Moussa Koné",
            role = "Technicien maintenance",
            shift = "Après-midi",
            teamName = "Équipe Bêta",
            phone = "+225 05 88 31 02",
            isActive = true,
            targetUnits = 1100
        ),
        EmployeeEntity(
            fullName = "Chantal Mensah",
            role = "Opérateur machine",
            shift = "Après-midi",
            teamName = "Équipe Bêta",
            phone = "+228 90 42 11 75",
            isActive = true,
            targetUnits = 1100
        ),
        EmployeeEntity(
            fullName = "Ibrahim Sow",
            role = "Chef de ligne",
            shift = "Nuit",
            teamName = "Équipe Gamma",
            phone = "+224 622 45 78 19",
            isActive = true,
            targetUnits = 1000
        ),
        EmployeeEntity(
            fullName = "Aïssata Bah",
            role = "Magasinier",
            shift = "Nuit",
            teamName = "Équipe Gamma",
            phone = "+226 70 19 88 43",
            isActive = true,
            targetUnits = 950
        ),
        EmployeeEntity(
            fullName = "Samuel Koffi",
            role = "Opérateur machine",
            shift = "Nuit",
            teamName = "Équipe Gamma",
            phone = "+225 01 44 67 21",
            isActive = false,
            targetUnits = 900
        )
    )

    fun sampleStockItems(): List<StockItemEntity> = listOf(
        StockItemEntity(
            name = "Huile de palme brute",
            category = "Matière première",
            unit = "L",
            availableQty = 2450.0,
            minThreshold = 800.0,
            supplier = "AgroPalm Côte d'Ivoire"
        ),
        StockItemEntity(
            name = "Soude caustique (perles)",
            category = "Additif",
            unit = "kg",
            availableQty = 140.0,
            minThreshold = 200.0,
            supplier = "Chimie Afrique SARL"
        ),
        StockItemEntity(
            name = "Préformes PET 1.5L",
            category = "Emballage",
            unit = "unités",
            availableQty = 6800.0,
            minThreshold = 2500.0,
            supplier = "PlastIndus Dakar"
        ),
        StockItemEntity(
            name = "Cartons d'emballage 12x",
            category = "Emballage",
            unit = "cartons",
            availableQty = 185.0,
            minThreshold = 250.0,
            supplier = "Cartonnerie de l'Ouest"
        ),
        StockItemEntity(
            name = "Sucre cristallisé",
            category = "Matière première",
            unit = "sacs",
            availableQty = 64.0,
            minThreshold = 25.0,
            supplier = "Sucrivoire Négoce"
        ),
        StockItemEntity(
            name = "Étiquettes adhésives M-G",
            category = "Consommable",
            unit = "rouleaux",
            availableQty = 42.0,
            minThreshold = 20.0,
            supplier = "ImpriTech Abidjan"
        ),
        StockItemEntity(
            name = "Fleurs de Bissap séchées",
            category = "Matière première",
            unit = "kg",
            availableQty = 310.0,
            minThreshold = 150.0,
            supplier = "Coopérative Kédougou"
        )
    )

    fun sampleStockMovements(stockIds: List<Long>, items: List<StockItemEntity>): List<StockMovementEntity> {
        if (stockIds.size < 4 || items.size < 4) return emptyList()
        val now = System.currentTimeMillis()
        return listOf(
            StockMovementEntity(
                stockItemId = stockIds[0],
                stockItemName = items[0].name,
                type = MgFlowConstants.MOVEMENT_IN,
                quantity = 1200.0,
                unit = items[0].unit,
                dateIso = DateUtils.offsetDaysIso(0),
                reason = "Livraison citerne fournisseur",
                createdAt = now - 5_000
            ),
            StockMovementEntity(
                stockItemId = stockIds[0],
                stockItemName = items[0].name,
                type = MgFlowConstants.MOVEMENT_OUT,
                quantity = 450.0,
                unit = items[0].unit,
                dateIso = DateUtils.offsetDaysIso(0),
                reason = "Consommation ligne raffinage 1",
                createdAt = now - 15_000
            ),
            StockMovementEntity(
                stockItemId = stockIds[1],
                stockItemName = items[1].name,
                type = MgFlowConstants.MOVEMENT_OUT,
                quantity = 85.0,
                unit = items[1].unit,
                dateIso = DateUtils.offsetDaysIso(-1),
                reason = "Fabrication Savon LOT-SM-114",
                createdAt = now - 86_400_000
            ),
            StockMovementEntity(
                stockItemId = stockIds[2],
                stockItemName = items[2].name,
                type = MgFlowConstants.MOVEMENT_IN,
                quantity = 4000.0,
                unit = items[2].unit,
                dateIso = DateUtils.offsetDaysIso(-2),
                reason = "Réapprovisionnement mensuel",
                createdAt = now - 172_800_000
            ),
            StockMovementEntity(
                stockItemId = stockIds[3],
                stockItemName = items[3].name,
                type = MgFlowConstants.MOVEMENT_OUT,
                quantity = 120.0,
                unit = items[3].unit,
                dateIso = DateUtils.offsetDaysIso(-3),
                reason = "Conditionnement commande grossiste",
                createdAt = now - 259_200_000
            )
        )
    }

    fun sampleIncidents(): List<IncidentEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            IncidentEntity(
                title = "Surchauffe moteur extrudeuse",
                machineName = "Extrudeuse E-200",
                category = "Panne machine",
                severity = "Critique",
                status = "Ouvert",
                dateIso = DateUtils.offsetDaysIso(0),
                downtimeMinutes = 45,
                description = "Température palier supérieure à 85°C. Arrêt de sécurité déclenché en attendant le remplacement du ventilateur.",
                createdAt = now - 12_000
            ),
            IncidentEntity(
                title = "Désalignement étiqueteuse",
                machineName = "Étiqueteuse Ligne A",
                category = "Qualité",
                severity = "Moyenne",
                status = "En cours",
                dateIso = DateUtils.offsetDaysIso(-1),
                downtimeMinutes = 25,
                description = "Décalage de 4 mm constaté sur les bouteilles 1.5L. Réglage optique du capteur en cours.",
                createdAt = now - 86_400_000
            ),
            IncidentEntity(
                title = "Micro-coupure réseau électrique",
                machineName = "Tableau général TGBT",
                category = "Énergie / Réseau",
                severity = "Moyenne",
                status = "Résolu",
                dateIso = DateUtils.offsetDaysIso(-2),
                downtimeMinutes = 18,
                description = "Bascule automatique sur le groupe électrogène G-1. Redémarrage complet des lignes sans perte matière.",
                createdAt = now - 172_800_000
            ),
            IncidentEntity(
                title = "Fuite légère vanne de dosage",
                machineName = "Doseuse D-04",
                category = "Panne machine",
                severity = "Faible",
                status = "Résolu",
                dateIso = DateUtils.offsetDaysIso(-4),
                downtimeMinutes = 15,
                description = "Joint torique remplacé par l'équipe de maintenance de l'après-midi.",
                createdAt = now - 345_600_000
            )
        )
    }
}
