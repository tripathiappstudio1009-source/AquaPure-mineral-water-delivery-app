package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.WaterRepository
import com.example.data.model.DEFAULT_MORNING_WINDOWS
import com.example.data.model.DeliveryScheduleSlot
import com.example.data.model.ScheduleDeliveryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AquaPure Water Delivery", appName)
  }

  @Test
  fun `test delivery schedule slot instant vs morning slot selection`() {
    val repository = WaterRepository()

    // Default slot is instant
    assertEquals(ScheduleDeliveryType.INSTANT, repository.scheduleSlot.value.type)

    // Select a specific morning slot
    val morningSlot = DeliveryScheduleSlot(
      type = ScheduleDeliveryType.MORNING_SLOT,
      selectedDate = "Tomorrow (Mon, 17 Aug)",
      selectedWindow = DEFAULT_MORNING_WINDOWS[0], // Early Sunrise 6:00 AM – 7:30 AM
      doorstepInstruction = "Silent drop (Leave outside doorstep)"
    )

    repository.setScheduleSlot(morningSlot)

    assertEquals(ScheduleDeliveryType.MORNING_SLOT, repository.scheduleSlot.value.type)
    assertEquals("6:00 AM – 7:30 AM", repository.scheduleSlot.value.selectedWindow.timeRange)
    assertEquals("Silent drop (Leave outside doorstep)", repository.scheduleSlot.value.doorstepInstruction)

    // Place order and check that scheduleSlot is attached
    val order = repository.placeOrder("UPI / QR Code Instant")
    assertNotNull(order.scheduleSlot)
    assertEquals(ScheduleDeliveryType.MORNING_SLOT, order.scheduleSlot?.type)
    assertEquals("6:00 AM – 7:30 AM", order.scheduleSlot?.selectedWindow?.timeRange)
  }
}

