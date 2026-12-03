package com.example

import com.example.model.BudgetUiState
import com.example.model.DateHelper
import com.example.model.PesoFormatter
import com.example.model.SurvivalStatus
import com.example.model.UtangItem
import com.example.model.computeRoundUpChange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculationsTest {

  @Test
  fun `daily allowance and weekly burn rate compute accurately`() {
    val state = BudgetUiState(
      remainingBalance = 3500.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 7L,
    )
    assertEquals(7, state.daysRemaining)
    assertEquals(500.0, state.baseDailyAllowance, 0.01)
    assertEquals(3500.0, state.weeklyBurnRate, 0.01)
    assertEquals(SurvivalStatus.SAFE, state.status)
  }

  @Test
  fun `petsa de peligro status switches between tight and critical`() {
    val tight = BudgetUiState(
      remainingBalance = 1500.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 5L,
    )
    assertEquals(SurvivalStatus.TIGHT, tight.status)

    val critical = BudgetUiState(
      remainingBalance = 700.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 5L,
    )
    assertEquals(SurvivalStatus.CRITICAL, critical.status)
  }

  @Test
  fun `tipid cuts increase daily cushion and extra survival days`() {
    val base = BudgetUiState(
      remainingBalance = 1400.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 7L,
    )
    val withCuts = base.copy(
      tipidCuts = base.tipidCuts.map {
        if (it.id == "iced_coffee") it.copy(isEnabled = true) else it
      }
    )
    assertEquals(140.0, withCuts.tipidDailyBoost, 0.01)
    assertEquals(980.0, withCuts.totalTipidSavings, 0.01)
    assertTrue(withCuts.extraSurvivalDays >= 4)
    assertEquals("₱1,400", PesoFormatter.format(1400.0))
  }

  @Test
  fun `target savings calculates daily set-aside and remaining allowance`() {
    val state = BudgetUiState(
      remainingBalance = 3500.0,
      targetSavings = 700.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 7L,
    )
    assertEquals(100.0, state.dailySavingsNeeded, 0.01)
    assertEquals(2800.0, state.spendableBalance, 0.01)
    assertEquals(400.0, state.baseDailyAllowance, 0.01)
    assertEquals(SurvivalStatus.TIGHT, state.status)
  }

  @Test
  fun `hard daily limit triggers critical warning earlier when allowance falls below it`() {
    val state = BudgetUiState(
      remainingBalance = 1400.0,
      hardDailyLimit = 300.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 5L,
    )
    assertEquals(280.0, state.baseDailyAllowance, 0.01)
    assertEquals(true, state.isBelowHardLimit)
    assertEquals(SurvivalStatus.CRITICAL, state.status)
  }

  @Test
  fun `locked emergency fund and utang reduce real daily allowance`() {
    val state = BudgetUiState(
      remainingBalance = 4000.0,
      lockedEmergencyFund = 1000.0,
      utangItems = listOf(
        UtangItem(id = "1", title = "Meralco", amount = 500.0, isRecurring = true)
      ),
      paydayEpochDay = DateHelper.todayEpochDay() + 5L,
    )
    assertEquals(2500.0, state.spendableBalance, 0.01)
    assertEquals(500.0, state.baseDailyAllowance, 0.01)
  }

  @Test
  fun `round up change calculates loose change to nearest increment`() {
    assertEquals(5.0, computeRoundUpChange(145.0, 10), 0.01)
    assertEquals(0.0, computeRoundUpChange(150.0, 10), 0.01)
    assertEquals(5.0, computeRoundUpChange(145.0, 50), 0.01)
    assertEquals(35.0, computeRoundUpChange(115.0, 50), 0.01)
  }

  @Test
  fun `petsa de peligro calculator projects 7-day cash decline accurately`() {
    val state = BudgetUiState(
      remainingBalance = 2000.0,
      lockedEmergencyFund = 200.0, // start cash = 1800
      calculatorDailySpend = 300.0,
    )
    val projection = state.sevenDayDeclineProjection()
    assertEquals(8, projection.size)
    assertEquals(1800.0, projection.first().second, 0.01)
    assertEquals(-300.0, projection.last().second, 0.01)
    assertEquals(2100.0, state.sevenDayTotalDecline(), 0.01)
    assertEquals(6, state.dayCashHitsZero())
  }

  @Test
  fun `paisa piso jar history tracks round up transactions and average deposit`() {
    val entries = listOf(
      com.example.model.PaisaPisoEntry(
        id = "j1",
        expenseId = "e1",
        expenseAmount = 145.0,
        roundUpSaved = 5.0,
        roundedToAmount = 150.0,
        increment = 10,
        category = com.example.model.ExpenseCategory.PAGKAIN,
        note = "Siomai rice",
        timestampMillis = 1000L,
      ),
      com.example.model.PaisaPisoEntry(
        id = "j2",
        expenseId = "e2",
        expenseAmount = 115.0,
        roundUpSaved = 35.0,
        roundedToAmount = 150.0,
        increment = 50,
        category = com.example.model.ExpenseCategory.PAMASAHE_LOAD,
        note = "Beep load",
        timestampMillis = 2000L,
      ),
    )
    val state = BudgetUiState(
      paisaPisoJar = 40.0,
      paisaPisoHistory = entries,
    )
    assertEquals(2, state.paisaPisoHistory.size)
    assertEquals(20.0, state.averageRoundUpDeposit, 0.01)
    assertEquals("₱5", PesoFormatter.formatExactIfNeeded(5.0))
    assertEquals("₱5.50", PesoFormatter.formatExactIfNeeded(5.5))
  }

  @Test
  fun `voice expense parser extracts amount category and note`() {
    val simple = com.example.model.parseVoiceExpense("Pagkain 150")
    assertEquals(150.0, simple.amount ?: 0.0, 0.01)
    assertEquals(com.example.model.ExpenseCategory.PAGKAIN, simple.category)
    assertEquals("", simple.note)

    val commute = com.example.model.parseVoiceExpense("150.50 pesos pamasahe jeep")
    assertEquals(150.5, commute.amount ?: 0.0, 0.01)
    assertEquals(com.example.model.ExpenseCategory.PAMASAHE_LOAD, commute.category)
    assertEquals("jeep", commute.note)

    val bills = com.example.model.parseVoiceExpense("Meralco bills 1,250")
    assertEquals(1250.0, bills.amount ?: 0.0, 0.01)
    assertEquals(com.example.model.ExpenseCategory.BILLS, bills.category)

    val other = com.example.model.parseVoiceExpense("Haircut 200")
    assertEquals(200.0, other.amount ?: 0.0, 0.01)
    assertEquals(com.example.model.ExpenseCategory.IBA_PA, other.category)
    assertEquals("Haircut", other.note)
  }

  @Test
  fun `daily progress ring computes consumed allowance ratio and pace accurately`() {
    val now = System.currentTimeMillis()
    val state = BudgetUiState(
      remainingBalance = 3250.0,
      paydayEpochDay = DateHelper.todayEpochDay() + 7L,
      expenses = listOf(
        com.example.model.ExpenseEntry(
          id = "e1",
          amount = 250.0,
          category = com.example.model.ExpenseCategory.PAGKAIN,
          note = "Lunch",
          timestampMillis = now,
        )
      ),
    )
    assertEquals(250.0, state.todaySpent, 0.01)
    assertEquals(500.0, state.todayStartSafeAllowance, 0.01)
    assertEquals(0.5f, state.dailyConsumedRatio, 0.01f)
    assertEquals(0.5f, state.dayElapsedPaceRatio(hourOfDay = 12, minute = 0), 0.01f)
  }
}
