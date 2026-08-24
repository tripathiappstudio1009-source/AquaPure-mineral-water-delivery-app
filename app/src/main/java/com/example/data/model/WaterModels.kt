package com.example.data.model

enum class ProductCategory(val displayName: String, val icon: String) {
    ALL("All Products", "💧"),
    TWENTY_LITRE_CANS("20L Cans", "🪣"),
    ALKALINE_MINERAL("Alkaline & Natural", "✨"),
    DISPENSERS_PUMPS("Pumps & Stands", "🚰"),
    BULK_OFFICE("Bulk & Corporate", "🏢")
}

enum class CanSwapOption(val label: String, val description: String, val badge: String) {
    SWAP_CAN("Swap Empty Can", "Return your empty 20L can. Pay water cost only.", "Save Deposit"),
    FIRST_TIME_PURCHASE("New Can (+ Deposit)", "Includes refundable security deposit per container.", "₹150 Deposit")
}

enum class DeliveryMode(val title: String, val eta: String, val icon: String, val note: String) {
    INSTANT("Instant Delivery", "15–30 Mins", "⚡", "From nearest AquaMicro Hub"),
    SCHEDULED_MORNING("Morning Slot", "6:00 AM – 8:00 AM", "🌅", "Fresh morning delivery"),
    SCHEDULED_EVENING("Evening Slot", "6:00 PM – 8:00 PM", "🌆", "After-work delivery slot")
}

enum class ScheduleDeliveryType(val label: String, val subtext: String, val icon: String) {
    INSTANT("Instant Delivery", "15–30 Mins Express", "⚡"),
    MORNING_SLOT("Morning Slot", "Schedule for Tomorrow / Future", "🌅")
}

data class MorningTimeWindow(
    val id: String,
    val title: String,
    val timeRange: String,
    val badge: String? = null,
    val icon: String = "🌅",
    val isAvailable: Boolean = true,
    val description: String = "Doorstep can swap"
)

val DEFAULT_MORNING_WINDOWS = listOf(
    MorningTimeWindow(
        id = "slot_early",
        title = "Early Sunrise Slot",
        timeRange = "6:00 AM – 7:30 AM",
        badge = "Kitchen Prep",
        icon = "🌅",
        description = "Ideal before morning cooking and breakfast"
    ),
    MorningTimeWindow(
        id = "slot_prime",
        title = "Prime Morning Slot",
        timeRange = "7:30 AM – 9:00 AM",
        badge = "Most Popular",
        icon = "☀️",
        description = "Regular morning swap before office hours"
    ),
    MorningTimeWindow(
        id = "slot_late",
        title = "Late Morning Slot",
        timeRange = "9:00 AM – 10:30 AM",
        badge = "Flexible",
        icon = "🌤️",
        description = "Relaxed doorstep handover"
    ),
    MorningTimeWindow(
        id = "slot_midday",
        title = "Pre-Noon Window",
        timeRange = "10:30 AM – 12:00 PM",
        badge = "Eco Route",
        icon = "💧",
        description = "Batched green delivery route"
    )
)

data class DeliveryScheduleSlot(
    val type: ScheduleDeliveryType = ScheduleDeliveryType.INSTANT,
    val selectedDate: String = "Tomorrow (Mon, 17 Aug)",
    val selectedWindow: MorningTimeWindow = DEFAULT_MORNING_WINDOWS[1],
    val silentDelivery: Boolean = false,
    val doorstepInstruction: String = "Ring bell & swap can"
) {
    val displaySummary: String
        get() = if (type == ScheduleDeliveryType.INSTANT) {
            "⚡ Instant (15–30 Mins)"
        } else {
            "🌅 $selectedDate • ${selectedWindow.timeRange}"
        }
}

data class WaterProduct(
    val id: String,
    val name: String,
    val brand: String,
    val volume: String,
    val price: Double,
    val depositAmount: Double = 0.0,
    val category: ProductCategory,
    val tdsPpm: Int,
    val phLevel: Double,
    val is20LCan: Boolean = false,
    val description: String,
    val minerals: List<String> = listOf("Magnesium", "Calcium", "Potassium", "Silica"),
    val purificationStages: Int = 8,
    val rating: Double = 4.9,
    val reviewCount: Int = 342,
    val inStock: Boolean = true,
    val isBestSeller: Boolean = false,
    val tag: String? = null
)

data class CartItem(
    val product: WaterProduct,
    val quantity: Int,
    val swapOption: CanSwapOption = CanSwapOption.SWAP_CAN
) {
    val waterTotal: Double
        get() = product.price * quantity

    val depositTotal: Double
        get() = if (product.is20LCan && swapOption == CanSwapOption.FIRST_TIME_PURCHASE) {
            product.depositAmount * quantity
        } else {
            0.0
        }

    val totalCost: Double
        get() = waterTotal + depositTotal
}

data class DeliveryAddress(
    val id: String = "addr_1",
    val title: String = "Home",
    val fullAddress: String = "Flat 402, Lotus Heights, Sector 42",
    val floorNumber: String = "4th Floor",
    val hasElevator: Boolean = true,
    val deliveryInstructions: String = "Leave near doorstep and ring bell for can swap"
)

enum class OrderStatus(val label: String, val step: Int, val description: String) {
    ORDER_CONFIRMED("Order Confirmed", 1, "Micro-hub received your order"),
    DISPATCHED_HUB("Dispatched from Hub", 2, "Sanitized cans loaded onto delivery van"),
    OUT_FOR_DELIVERY("Out for Delivery", 3, "Partner is 6 mins away"),
    DELIVERED("Delivered & Swapped", 4, "Empty cans received & fresh cans delivered")
}

enum class CanCollectionStep(
    val label: String,
    val subtext: String,
    val icon: String,
    val stepIndex: Int
) {
    NOT_APPLICABLE("No Can Swap", "Direct purchase with no return cans", "📦", 0),
    SCHEDULED("Can Swap Scheduled", "Driver notified of 2 empty return cans", "📋", 1),
    INSPECTION_PENDING("Inspection on Arrival", "Driver verifying can seals & physical condition", "🔍", 2),
    VERIFIED_COLLECTED("Cans Collected & Swapped", "Refund/deposit waiver applied to account", "✅", 3)
}

data class CanCollectionTracker(
    val cansExpected: Int = 2,
    val cansInspected: Int = 2,
    val depositWaivedAmount: Double = 300.0,
    val status: CanCollectionStep = CanCollectionStep.INSPECTION_PENDING,
    val hygieneGrade: String = "Grade A+ (Sterilizable)",
    val barcodeVerified: Boolean = true,
    val notes: String = "2x 20L BIS-certified cans ready at doorstep",
    val collectedTime: String = "Pending delivery partner arrival"
)

data class DriverTelemetry(
    val speedKmph: Int = 24,
    val distanceRemainingKm: Double = 1.4,
    val batteryPercent: Int = 86,
    val vanTemperatureCelsius: Int = 18,
    val waterSanitizationBatch: String = "UV-O3-BATCH-892A",
    val phCertified: Double = 8.2,
    val handoverOtp: String = "4829"
)

data class WaterOrder(
    val id: String,
    val orderNumber: String,
    val items: List<CartItem>,
    val waterSubtotal: Double,
    val depositSubtotal: Double,
    val deliveryFee: Double,
    val discount: Double,
    val totalAmount: Double,
    val deliveryMode: DeliveryMode,
    val address: DeliveryAddress,
    val status: OrderStatus,
    val riderName: String = "Rajesh Kumar",
    val riderPhone: String = "+91 98765 43210",
    val riderVehicle: String = "AquaPure EV Van (DL-08-AQ-4412)",
    val riderRating: Double = 4.95,
    val estimatedArrival: String = "18 mins",
    val progressFraction: Float = 0.65f,
    val orderTime: String = "Just now",
    val cansToSwapCount: Int = 2,
    val scheduleSlot: DeliveryScheduleSlot? = null,
    val canCollection: CanCollectionTracker = CanCollectionTracker(cansExpected = cansToSwapCount),
    val telemetry: DriverTelemetry = DriverTelemetry()
)

data class CanWalletState(
    val cansInPossession: Int = 4,
    val refundableDepositPerCan: Double = 150.0,
    val totalDepositHeld: Double = 600.0,
    val pendingReturnRequests: Int = 0,
    val lastReturnedDate: String = "12 Aug, 2026",
    val totalCansSwappedLifetime: Int = 38
)

data class SubscriptionPlan(
    val id: String,
    val product: WaterProduct,
    val quantityPerDelivery: Int = 2,
    val frequencyLabel: String = "Every 3 Days",
    val deliverySlot: String = "6:00 AM – 8:00 AM",
    val nextDeliveryDate: String = "Tomorrow, Aug 17",
    val isActive: Boolean = true,
    val autoSwapCans: Boolean = true
)
