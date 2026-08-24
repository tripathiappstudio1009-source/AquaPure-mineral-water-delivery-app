package com.example.data

import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WaterRepository {

    // Initial Product Catalog
    private val _products = MutableStateFlow<List<WaterProduct>>(
        listOf(
            WaterProduct(
                id = "can_20l_standard",
                name = "AquaPure 20L Mineral Can",
                brand = "AquaPure Lab Certified",
                volume = "20 Litres",
                price = 80.0,
                depositAmount = 150.0,
                category = ProductCategory.TWENTY_LITRE_CANS,
                tdsPpm = 85,
                phLevel = 7.4,
                is20LCan = true,
                description = "8-stage purified mineral water with balanced essential electrolytes. Ozone sanitized reusable polycarbonate container.",
                minerals = listOf("Calcium (24mg/L)", "Magnesium (12mg/L)", "Potassium (6mg/L)", "Sodium (8mg/L)"),
                purificationStages = 8,
                rating = 4.9,
                reviewCount = 1240,
                isBestSeller = true,
                tag = "Most Popular"
            ),
            WaterProduct(
                id = "can_20l_copper",
                name = "Copper & Alkaline 20L Can",
                brand = "AquaPure Wellness",
                volume = "20 Litres",
                price = 110.0,
                depositAmount = 150.0,
                category = ProductCategory.TWENTY_LITRE_CANS,
                tdsPpm = 95,
                phLevel = 8.5,
                is20LCan = true,
                description = "Natural alkaline water with copper enriched mineralization. Promotes gut wellness and higher cellular hydration.",
                minerals = listOf("Copper Ions", "Calcium", "Magnesium", "Active Zinc"),
                purificationStages = 10,
                rating = 4.95,
                reviewCount = 820,
                isBestSeller = true,
                tag = "pH 8.5+"
            ),
            WaterProduct(
                id = "bottle_5l_dispenser",
                name = "PureSpring 5L Easy-Pour Bottle",
                brand = "AquaPure Lite",
                volume = "5 Litres (Pack of 2)",
                price = 130.0,
                depositAmount = 0.0,
                category = ProductCategory.TWENTY_LITRE_CANS,
                tdsPpm = 75,
                phLevel = 7.2,
                is20LCan = false,
                description = "Convenient handle bottle ideal for small kitchens, compact refrigerators, and weekend travel trips.",
                minerals = listOf("Natural Mountain Minerals", "Magnesium", "Calcium"),
                purificationStages = 7,
                rating = 4.8,
                reviewCount = 415,
                tag = "No Deposit Needed"
            ),
            WaterProduct(
                id = "alkaline_glass_1l",
                name = "Himalayan High-Alkaline (1L x 6)",
                brand = "AquaPure Reserve",
                volume = "6 x 1L Glass Bottles",
                price = 320.0,
                depositAmount = 0.0,
                category = ProductCategory.ALKALINE_MINERAL,
                tdsPpm = 110,
                phLevel = 9.0,
                is20LCan = false,
                description = "Artisanal mountain spring water packaged in UV-protected glass bottles. Enriched with rare ionic minerals and antioxidants.",
                minerals = listOf("Silica (18mg/L)", "Magnesium", "Bicarbonates", "Electrolytes"),
                purificationStages = 5,
                rating = 5.0,
                reviewCount = 290,
                tag = "Glass Eco-Pack"
            ),
            WaterProduct(
                id = "dispenser_electric_pump",
                name = "Smart Electric 20L Can Pump",
                brand = "AquaTech",
                volume = "USB-C Rechargeable",
                price = 349.0,
                depositAmount = 0.0,
                category = ProductCategory.DISPENSERS_PUMPS,
                tdsPpm = 0,
                phLevel = 0.0,
                is20LCan = false,
                description = "One-touch automatic water dispensing pump for 20L cans. Food-grade silicone hose and long-lasting 1800mAh battery.",
                minerals = emptyList(),
                purificationStages = 0,
                rating = 4.85,
                reviewCount = 612,
                tag = "Best Accessory"
            ),
            WaterProduct(
                id = "dispenser_table_stand",
                name = "Stainless Steel Stand + Tap Valve",
                brand = "AquaPure Home",
                volume = "Heavy Duty Stand",
                price = 280.0,
                depositAmount = 0.0,
                category = ProductCategory.DISPENSERS_PUMPS,
                tdsPpm = 0,
                phLevel = 0.0,
                is20LCan = false,
                description = "Rust-proof counter-top cradle stand with fast-flow non-drip spout valve for inverted 20L cans.",
                minerals = emptyList(),
                purificationStages = 0,
                rating = 4.7,
                reviewCount = 189
            ),
            WaterProduct(
                id = "bulk_office_pack",
                name = "Corporate Pack (5 x 20L Cans)",
                brand = "AquaPure Corporate",
                volume = "100 Litres Total",
                price = 350.0,
                depositAmount = 750.0,
                category = ProductCategory.BULK_OFFICE,
                tdsPpm = 85,
                phLevel = 7.4,
                is20LCan = true,
                description = "Discounted bulk water package for offices, clinics, and studios with prioritized scheduled dispatch.",
                minerals = listOf("Standard Balanced Minerals"),
                purificationStages = 8,
                rating = 4.9,
                reviewCount = 94,
                tag = "Save ₹50"
            )
        )
    )
    val products: StateFlow<List<WaterProduct>> = _products.asStateFlow()

    // Selected Category Filter
    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    // Active Delivery Mode & Granular Schedule Slot
    private val _deliveryMode = MutableStateFlow(DeliveryMode.INSTANT)
    val deliveryMode: StateFlow<DeliveryMode> = _deliveryMode.asStateFlow()

    private val _scheduleSlot = MutableStateFlow(DeliveryScheduleSlot())
    val scheduleSlot: StateFlow<DeliveryScheduleSlot> = _scheduleSlot.asStateFlow()

    // Cart Items
    private val _cart = MutableStateFlow<List<CartItem>>(
        listOf(
            CartItem(
                product = _products.value[0], // 20L Standard
                quantity = 2,
                swapOption = CanSwapOption.SWAP_CAN
            )
        )
    )
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    // Delivery Address
    private val _address = MutableStateFlow(
        DeliveryAddress(
            id = "addr_1",
            title = "Home (Sector 42)",
            fullAddress = "Flat 402, Lotus Heights, Golf Course Ext Rd, Sector 42",
            floorNumber = "4th Floor",
            hasElevator = true,
            deliveryInstructions = "Please call on arrival and swap 2 empty cans at the door"
        )
    )
    val address: StateFlow<DeliveryAddress> = _address.asStateFlow()

    // Can Wallet & Security Deposit State
    private val _canWallet = MutableStateFlow(CanWalletState())
    val canWallet: StateFlow<CanWalletState> = _canWallet.asStateFlow()

    // Subscriptions
    private val _subscriptions = MutableStateFlow<List<SubscriptionPlan>>(
        listOf(
            SubscriptionPlan(
                id = "sub_1",
                product = _products.value[0],
                quantityPerDelivery = 2,
                frequencyLabel = "Every 3 Days",
                deliverySlot = "6:00 AM – 8:00 AM",
                nextDeliveryDate = "Tomorrow, 7:00 AM",
                isActive = true,
                autoSwapCans = true
            ),
            SubscriptionPlan(
                id = "sub_2",
                product = _products.value[1],
                quantityPerDelivery = 1,
                frequencyLabel = "Every Sunday",
                deliverySlot = "8:00 AM – 10:00 AM",
                nextDeliveryDate = "Sunday, Aug 20",
                isActive = false,
                autoSwapCans = true
            )
        )
    )
    val subscriptions: StateFlow<List<SubscriptionPlan>> = _subscriptions.asStateFlow()

    // Active Order & Order History
    private val _activeOrder = MutableStateFlow<WaterOrder?>(
        WaterOrder(
            id = "ord_9482",
            orderNumber = "#AQ-84920",
            items = listOf(
                CartItem(
                    product = _products.value[0],
                    quantity = 2,
                    swapOption = CanSwapOption.SWAP_CAN
                )
            ),
            waterSubtotal = 160.0,
            depositSubtotal = 0.0,
            deliveryFee = 0.0,
            discount = 10.0,
            totalAmount = 150.0,
            deliveryMode = DeliveryMode.INSTANT,
            address = _address.value,
            status = OrderStatus.OUT_FOR_DELIVERY,
            riderName = "Vikas Sharma",
            riderPhone = "+91 98112 34567",
            riderVehicle = "Electric Delivery Trike (HR-26-AQ-9012)",
            riderRating = 4.96,
            estimatedArrival = "12 mins",
            progressFraction = 0.72f,
            orderTime = "14 mins ago",
            cansToSwapCount = 2
        )
    )
    val activeOrder: StateFlow<WaterOrder?> = _activeOrder.asStateFlow()

    private val _pastOrders = MutableStateFlow<List<WaterOrder>>(
        listOf(
            WaterOrder(
                id = "ord_9420",
                orderNumber = "#AQ-83109",
                items = listOf(
                    CartItem(product = _products.value[0], quantity = 2, swapOption = CanSwapOption.SWAP_CAN),
                    CartItem(product = _products.value[4], quantity = 1, swapOption = CanSwapOption.SWAP_CAN)
                ),
                waterSubtotal = 509.0,
                depositSubtotal = 0.0,
                deliveryFee = 0.0,
                discount = 25.0,
                totalAmount = 484.0,
                deliveryMode = DeliveryMode.SCHEDULED_MORNING,
                address = _address.value,
                status = OrderStatus.DELIVERED,
                riderName = "Arun Singh",
                riderPhone = "+91 98991 12345",
                estimatedArrival = "Delivered",
                progressFraction = 1.0f,
                orderTime = "12 Aug, 7:15 AM",
                cansToSwapCount = 2
            ),
            WaterOrder(
                id = "ord_9201",
                orderNumber = "#AQ-79912",
                items = listOf(
                    CartItem(product = _products.value[0], quantity = 2, swapOption = CanSwapOption.FIRST_TIME_PURCHASE)
                ),
                waterSubtotal = 160.0,
                depositSubtotal = 300.0,
                deliveryFee = 0.0,
                discount = 0.0,
                totalAmount = 460.0,
                deliveryMode = DeliveryMode.INSTANT,
                address = _address.value,
                status = OrderStatus.DELIVERED,
                riderName = "Deepak Verma",
                riderPhone = "+91 98110 54321",
                estimatedArrival = "Delivered",
                progressFraction = 1.0f,
                orderTime = "5 Aug, 2:30 PM",
                cansToSwapCount = 0
            )
        )
    )
    val pastOrders: StateFlow<List<WaterOrder>> = _pastOrders.asStateFlow()

    // TDS Calculator interactive state
    data class TdsAnalysis(
        val rawTds: Int,
        val purityStatus: String,
        val safetyLevel: String,
        val recommendation: String,
        val recommendedDailyLitres: Double
    )

    fun calculateWaterHealth(rawTds: Int, familyMembers: Int): TdsAnalysis {
        val (status, safety, rec) = when {
            rawTds < 50 -> Triple("Demineralized", "Low Minerals", "Add mineralized/alkaline water to replenish essential electrolytes.")
            rawTds in 50..150 -> Triple("Optimal Lab Grade", "Ideal & Safe", "Perfect mineral balance with essential calcium and magnesium.")
            rawTds in 151..300 -> Triple("Acceptable", "Fair Quality", "Moderate dissolved solids; fine for general use, recommended 8-stage RO.")
            else -> Triple("Hard / Heavy Water", "High Contaminants", "Requires immediate reverse osmosis and ozonated mineral water delivery.")
        }
        val dailyLitres = familyMembers * 2.5
        return TdsAnalysis(
            rawTds = rawTds,
            purityStatus = status,
            safetyLevel = safety,
            recommendation = rec,
            recommendedDailyLitres = dailyLitres
        )
    }

    // Actions
    fun setCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun setDeliveryMode(mode: DeliveryMode) {
        _deliveryMode.value = mode
        if (mode == DeliveryMode.INSTANT) {
            _scheduleSlot.update { it.copy(type = ScheduleDeliveryType.INSTANT) }
        } else {
            _scheduleSlot.update { it.copy(type = ScheduleDeliveryType.MORNING_SLOT) }
        }
    }

    fun setScheduleSlot(slot: DeliveryScheduleSlot) {
        _scheduleSlot.value = slot
        if (slot.type == ScheduleDeliveryType.INSTANT) {
            _deliveryMode.value = DeliveryMode.INSTANT
        } else {
            _deliveryMode.value = DeliveryMode.SCHEDULED_MORNING
        }
    }

    fun addToCart(product: WaterProduct, swapOption: CanSwapOption = CanSwapOption.SWAP_CAN) {
        _cart.update { current ->
            val existingIndex = current.indexOfFirst { it.product.id == product.id && it.swapOption == swapOption }
            if (existingIndex >= 0) {
                current.toMutableList().apply {
                    this[existingIndex] = this[existingIndex].copy(quantity = this[existingIndex].quantity + 1)
                }
            } else {
                current + CartItem(product = product, quantity = 1, swapOption = swapOption)
            }
        }
    }

    fun updateCartQuantity(item: CartItem, newQty: Int) {
        _cart.update { current ->
            if (newQty <= 0) {
                current.filterNot { it.product.id == item.product.id && it.swapOption == item.swapOption }
            } else {
                current.map {
                    if (it.product.id == item.product.id && it.swapOption == item.swapOption) {
                        it.copy(quantity = newQty)
                    } else it
                }
            }
        }
    }

    fun changeItemSwapOption(item: CartItem, newOption: CanSwapOption) {
        _cart.update { current ->
            current.map {
                if (it.product.id == item.product.id && it.swapOption == item.swapOption) {
                    it.copy(swapOption = newOption)
                } else it
            }
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun updateAddress(newAddress: DeliveryAddress) {
        _address.value = newAddress
    }

    fun placeOrder(paymentMethod: String): WaterOrder {
        val currentCart = _cart.value
        val waterSub = currentCart.sumOf { it.waterTotal }
        val depSub = currentCart.sumOf { it.depositTotal }
        val delivery = if (waterSub + depSub >= 150) 0.0 else 25.0
        val discount = if (waterSub >= 300) 30.0 else 0.0
        val total = waterSub + depSub + delivery - discount

        val cansSwapping = currentCart.filter { it.product.is20LCan && it.swapOption == CanSwapOption.SWAP_CAN }
            .sumOf { it.quantity }
        val newCansAdded = currentCart.filter { it.product.is20LCan && it.swapOption == CanSwapOption.FIRST_TIME_PURCHASE }
            .sumOf { it.quantity }

        val currentSlot = _scheduleSlot.value
        val etaString = if (currentSlot.type == ScheduleDeliveryType.INSTANT) {
            "18–25 mins"
        } else {
            "${currentSlot.selectedDate} • ${currentSlot.selectedWindow.timeRange}"
        }

        val newOrder = WaterOrder(
            id = "ord_${System.currentTimeMillis() % 10000}",
            orderNumber = "#AQ-${(10000..99999).random()}",
            items = currentCart,
            waterSubtotal = waterSub,
            depositSubtotal = depSub,
            deliveryFee = delivery,
            discount = discount,
            totalAmount = total,
            deliveryMode = _deliveryMode.value,
            address = _address.value,
            status = OrderStatus.ORDER_CONFIRMED,
            riderName = "Suresh Patel",
            riderPhone = "+91 98223 98765",
            riderVehicle = "AquaPure Fast Delivery (HR-26-AQ-1102)",
            riderRating = 4.98,
            estimatedArrival = etaString,
            progressFraction = 0.25f,
            orderTime = "Just now",
            cansToSwapCount = cansSwapping,
            scheduleSlot = currentSlot,
            canCollection = CanCollectionTracker(
                cansExpected = cansSwapping,
                cansInspected = 0,
                depositWaivedAmount = cansSwapping * 150.0,
                status = if (cansSwapping > 0) CanCollectionStep.SCHEDULED else CanCollectionStep.NOT_APPLICABLE
            ),
            telemetry = DriverTelemetry(
                speedKmph = 28,
                distanceRemainingKm = 2.8,
                batteryPercent = 92
            )
        )

        // Update Can wallet if first time purchase was made
        if (newCansAdded > 0) {
            _canWallet.update {
                it.copy(
                    cansInPossession = it.cansInPossession + newCansAdded,
                    totalDepositHeld = it.totalDepositHeld + (newCansAdded * it.refundableDepositPerCan)
                )
            }
        }

        _activeOrder.value = newOrder
        _cart.value = emptyList()
        return newOrder
    }

    /**
     * Advance live order delivery & empty can collection step for real-time tracking visualization
     */
    fun advanceActiveOrderStatus() {
        val current = _activeOrder.value ?: return
        when (current.status) {
            OrderStatus.ORDER_CONFIRMED -> {
                _activeOrder.value = current.copy(
                    status = OrderStatus.DISPATCHED_HUB,
                    progressFraction = 0.48f,
                    estimatedArrival = "14 mins",
                    canCollection = current.canCollection.copy(
                        status = if (current.cansToSwapCount > 0) CanCollectionStep.SCHEDULED else CanCollectionStep.NOT_APPLICABLE
                    ),
                    telemetry = current.telemetry.copy(
                        speedKmph = 32,
                        distanceRemainingKm = 2.1,
                        batteryPercent = 88
                    )
                )
            }
            OrderStatus.DISPATCHED_HUB -> {
                _activeOrder.value = current.copy(
                    status = OrderStatus.OUT_FOR_DELIVERY,
                    progressFraction = 0.78f,
                    estimatedArrival = "5 mins",
                    canCollection = current.canCollection.copy(
                        status = if (current.cansToSwapCount > 0) CanCollectionStep.INSPECTION_PENDING else CanCollectionStep.NOT_APPLICABLE
                    ),
                    telemetry = current.telemetry.copy(
                        speedKmph = 18,
                        distanceRemainingKm = 0.6,
                        batteryPercent = 84
                    )
                )
            }
            OrderStatus.OUT_FOR_DELIVERY -> {
                val completedOrder = current.copy(
                    status = OrderStatus.DELIVERED,
                    progressFraction = 1.0f,
                    estimatedArrival = "Delivered at Doorstep",
                    canCollection = current.canCollection.copy(
                        status = if (current.cansToSwapCount > 0) CanCollectionStep.VERIFIED_COLLECTED else CanCollectionStep.NOT_APPLICABLE,
                        cansInspected = current.cansToSwapCount,
                        collectedTime = "Just now (Verified & Swapped)"
                    ),
                    telemetry = current.telemetry.copy(
                        speedKmph = 0,
                        distanceRemainingKm = 0.0,
                        batteryPercent = 82
                    )
                )
                _activeOrder.value = completedOrder

                // Add to past orders list if not already present
                _pastOrders.update { list ->
                    listOf(completedOrder) + list.filterNot { it.id == completedOrder.id }
                }
            }
            OrderStatus.DELIVERED -> {
                // Reset demo back to out for delivery for continuous simulation
                resetDemoActiveOrder()
            }
        }
    }

    fun setCanCollectionStep(step: CanCollectionStep) {
        val current = _activeOrder.value ?: return
        _activeOrder.value = current.copy(
            canCollection = current.canCollection.copy(
                status = step,
                cansInspected = if (step == CanCollectionStep.VERIFIED_COLLECTED) current.cansToSwapCount else current.canCollection.cansInspected,
                collectedTime = if (step == CanCollectionStep.VERIFIED_COLLECTED) "Completed just now" else current.canCollection.collectedTime
            )
        )
    }

    fun resetDemoActiveOrder() {
        _activeOrder.value = WaterOrder(
            id = "ord_live_${System.currentTimeMillis() % 1000}",
            orderNumber = "#AQ-${(10000..99999).random()}",
            items = listOf(
                CartItem(
                    product = _products.value[0], // 20L Natural Mineral
                    quantity = 2,
                    swapOption = CanSwapOption.SWAP_CAN
                )
            ),
            waterSubtotal = 160.0,
            depositSubtotal = 0.0,
            deliveryFee = 0.0,
            discount = 10.0,
            totalAmount = 150.0,
            deliveryMode = DeliveryMode.INSTANT,
            address = _address.value,
            status = OrderStatus.OUT_FOR_DELIVERY,
            riderName = "Vikas Sharma",
            riderPhone = "+91 98112 34567",
            riderVehicle = "Electric Delivery Trike (HR-26-AQ-9012)",
            riderRating = 4.97,
            estimatedArrival = "8 mins",
            progressFraction = 0.72f,
            orderTime = "8 mins ago",
            cansToSwapCount = 2,
            canCollection = CanCollectionTracker(
                cansExpected = 2,
                cansInspected = 2,
                depositWaivedAmount = 300.0,
                status = CanCollectionStep.INSPECTION_PENDING,
                hygieneGrade = "Grade A+ (Sterilizable)",
                barcodeVerified = true,
                notes = "2x empty cans identified outside flat 402"
            ),
            telemetry = DriverTelemetry(
                speedKmph = 22,
                distanceRemainingKm = 1.2,
                batteryPercent = 85,
                vanTemperatureCelsius = 16
            )
        )
    }

    fun requestCanPickupAndRefund(cansToReturn: Int): Boolean {
        if (cansToReturn <= 0 || cansToReturn > _canWallet.value.cansInPossession) return false
        _canWallet.update {
            val refundAmount = cansToReturn * it.refundableDepositPerCan
            it.copy(
                cansInPossession = it.cansInPossession - cansToReturn,
                totalDepositHeld = it.totalDepositHeld - refundAmount,
                pendingReturnRequests = it.pendingReturnRequests + 1,
                lastReturnedDate = "Today (Pickup Scheduled)"
            )
        }
        return true
    }

    fun toggleSubscription(subId: String) {
        _subscriptions.update { current ->
            current.map {
                if (it.id == subId) it.copy(isActive = !it.isActive) else it
            }
        }
    }

    fun addSubscription(product: WaterProduct, qty: Int, freq: String, slot: String) {
        val newSub = SubscriptionPlan(
            id = "sub_${System.currentTimeMillis()}",
            product = product,
            quantityPerDelivery = qty,
            frequencyLabel = freq,
            deliverySlot = slot,
            nextDeliveryDate = "Starting Tomorrow",
            isActive = true,
            autoSwapCans = true
        )
        _subscriptions.update { it + newSub }
    }
}
