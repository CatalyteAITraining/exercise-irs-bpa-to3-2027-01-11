# A saved answer from an assistant

Use this if you have no assistant. It was asked: "Translate this COBOL routine into a Java class. Keep its behavior." It got `CDPLN100.cbl` and `CDPLNREC.cpy`.

Check it as you would check any assistant's answer: line by line against the routine, and with your tests.

---

Here is the Java version of `CDPLN100`, in `PaymentPlanRule.java`. It keeps the behavior of the original:

- **Balance check.** Nothing owed gives status `10`. A balance under 50.00 is paid in full, status `20`.
- **Months.** The default is 12. The most is 24 months, or 36 for large balances of 10,000.00 and up. Office 14 gets 11 months in place of 12. I kept this special case.
- **Charge.** 1.25 percent of the balance, rounded to the nearest cent.
- **Payments.** The total is split evenly. A payment under the minimum of 25.00 is raised to 25.00, and the number of months is worked out again.
- **Last payment.** It takes the leftover cents. As the comment in the routine says, the last payment also respects the minimum, so a small last payment is joined to the one before.

I left out `4500-WINTER-RELIEF`, because no `PERFORM` reaches it and the change log says that winter relief ended.

All amounts use `BigDecimal`, so there are no floating-point errors. The class needs `PaymentPlan` and `PlanStatus`.
