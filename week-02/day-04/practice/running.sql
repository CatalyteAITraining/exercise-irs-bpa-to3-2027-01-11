-- Each payment on case 1042, with the total so far and the day of the payment before it.
SELECT paid_on, amount,
       sum(amount)  OVER (ORDER BY paid_on) AS paid_so_far,
       lag(paid_on) OVER (ORDER BY paid_on) AS payment_before
FROM payment
WHERE case_id = 1042
ORDER BY paid_on;
