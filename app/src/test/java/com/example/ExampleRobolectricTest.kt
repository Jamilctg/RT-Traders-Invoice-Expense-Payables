package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BackupJsonCodec
import com.example.data.BackupPayload
import com.example.data.CourierRecord
import com.example.data.ExpenseItem
import com.example.data.ExpenseRecord
import com.example.data.InvoiceItem
import com.example.data.InvoiceRecord
import com.example.data.PayableRecord
import com.example.data.ProductRecord
import com.example.data.RtDatabase
import com.example.data.RtRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches RT Traders`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RT Traders", appName)
    }

    @Test
    fun `backup json round trip matches HTML schema`() {
        val payload = BackupPayload(
            invoices = listOf(
                InvoiceRecord(
                    id = "RT-20261231-1001",
                    type = "Customer Order",
                    date = "2026-12-31",
                    name = "রহিম",
                    phone = "01711111111",
                    address = "ঢাকা",
                    items = listOf(InvoiceItem("ফ্যান", 2500.0)),
                    subtotal = 2500.0,
                    advance = 500.0,
                    advanceMethod = "bKash",
                    due = 2000.0,
                )
            ),
            expenses = listOf(
                ExpenseRecord(
                    id = "EXP-20261231-2002",
                    date = "2026-12-31",
                    items = listOf(ExpenseItem("যাতায়াত", 150.0)),
                    amount = 150.0,
                    note = "যাতায়াত (৳ 150)",
                    method = "Cash",
                )
            ),
            payables = listOf(
                PayableRecord(
                    id = "PAY-20261231-3003",
                    date = "2026-12-31",
                    name = "করিম",
                    phone = "01822222222",
                    address = "চট্টগ্রাম",
                    note = "মাল ক্রয়",
                    amount = 1200.0,
                )
            ),
            categories = listOf("সাধারণ", "ইলেকট্রনিক্স"),
            products = listOf(
                ProductRecord(
                    id = "PRD-20261231-4004",
                    name = "ফ্যান",
                    category = "ইলেকট্রনিক্স",
                    price = 2500.0,
                    unit = "পিস",
                )
            ),
            courierPays = listOf(
                CourierRecord(
                    id = "CR-20261231-5005",
                    date = "2026-12-31",
                    name = "Steadfast",
                    invoice = "SF-99",
                    method = "Bank",
                    amount = 3000.0,
                )
            ),
        )

        val json = BackupJsonCodec.toBackupJson(payload)
        assertTrue(json.contains("\"courierPays\""))
        val parsed = BackupJsonCodec.parseBackupJson(json, "2026-12-31")
        assertEquals(1, parsed.invoices.size)
        assertEquals("RT-20261231-1001", parsed.invoices.first().id)
        assertEquals(2000.0, parsed.invoices.first().due, 0.001)
        assertEquals(1, parsed.expenses.size)
        assertEquals(1, parsed.payables.size)
        assertEquals(listOf("সাধারণ", "ইলেকট্রনিক্স"), parsed.categories)
        assertEquals(1, parsed.products.size)
        assertEquals(1, parsed.courierPays.size)
    }

    @Test
    fun `merge restore preserves previous data`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, RtDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = RtRepository(context, db.rtDao())
            repo.ensureDefaultCategory()
            val oldInv = InvoiceRecord(
                id = "RT-OLD-1",
                type = "Direct Shop Sale",
                date = "2026-12-01",
                name = "পুরানো ক্রেতা",
                phone = "",
                address = "",
                items = listOf(InvoiceItem("লাইট", 500.0)),
                subtotal = 500.0,
                advance = 0.0,
                advanceMethod = "",
                due = 500.0,
            )
            repo.saveInvoice(oldInv)

            val incomingLegacyJson = """
                {
                  "invoices": [
                    {
                      "id": "RT-NEW-2",
                      "type": "Customer Order",
                      "date": "2026-12-31",
                      "name": "নতুন ক্রেতা",
                      "items": [{"name": "ফ্যান", "price": "1500"}],
                      "subtotal": "1500",
                      "advance": "500",
                      "due": "1000"
                    }
                  ],
                  "expenses": [
                    {
                      "id": "EXP-LEGACY-1",
                      "date": "2026-12-31",
                      "note": "চা নাস্তা",
                      "amount": "80",
                      "method": "Cash"
                    }
                  ]
                }
            """.trimIndent()
            val parsed = BackupJsonCodec.parseBackupJson(incomingLegacyJson, "2026-12-31")
            repo.restoreBackup(parsed, merge = true)

            val allInvoices = repo.invoices.first()
            assertEquals(2, allInvoices.size)
            assertTrue(allInvoices.any { it.id == "RT-OLD-1" })
            assertTrue(allInvoices.any { it.id == "RT-NEW-2" })

            val allExpenses = repo.expenses.first()
            assertEquals(1, allExpenses.size)
            assertEquals(80.0, allExpenses.first().amount, 0.001)
            assertEquals("চা নাস্তা", allExpenses.first().items.first().note)
        } finally {
            db.close()
        }
    }
}
