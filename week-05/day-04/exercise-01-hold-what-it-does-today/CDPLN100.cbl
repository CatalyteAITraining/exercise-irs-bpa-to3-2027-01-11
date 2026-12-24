000100 IDENTIFICATION DIVISION.
000200 PROGRAM-ID.    CDPLN100.
000300 AUTHOR.        CASE DESK SYSTEMS.
000400 DATE-WRITTEN.  09/16/88.
000500******************************************************************
000600*  CDPLN100 - SPLIT A CASE BALANCE INTO MONTHLY PAYMENTS         *
000700*                                                                *
000800*  TRAINING ROUTINE. THE CASE DESK AND ITS RULE ARE MADE UP.     *
000900*  THIS IS NOT AN IRS RULE, RATE, LIMIT OR PROCEDURE.            *
001000*                                                                *
001100*  CALLED BY   : THE NIGHTLY PLAN RUN, ONCE FOR EACH CASE        *
001200*  PARAMETER   : PL-PLAN-AREA (COPY CDPLNREC)                    *
001300*  FILES       : NONE                                            *
001400*----------------------------------------------------------------*
001500*  CHANGE LOG                                                    *
001600*  DATE      BY   REQUEST  WHAT                                  *
001700*  09/16/88  RJM           ORIGINAL                              *
001800*  11/04/91  RJM  REQ0417  WINTER RELIEF ADDED                   *
001900*  03/02/93  DKS  REQ0588  CHARGE OF 1.25 PERCENT ADDED          *
002000*  08/19/94  DKS  REQ0731  36 MONTHS FOR LARGE BALANCES          *
002100*  02/27/96  TLB  REQ0902  OFFICE 14, SEE 2000                   *
002200*  05/11/98  TLB  REQ1146  MINIMUM RAISED FROM 10.00 TO 25.00    *
002300*                          LAST PAYMENT NOW TAKES WHAT IS LEFT   *
002400*  10/08/01  PWH  REQ1390  WINTER RELIEF ENDED                   *
002500******************************************************************
002600 ENVIRONMENT DIVISION.
002700 DATA DIVISION.
002800 WORKING-STORAGE SECTION.
002900 01  WS-CONSTANTS.
003000     05  WS-SMALL-BALANCE        PIC S9(07)V99  COMP-3
003100                                 VALUE +50.00.
003200     05  WS-LARGE-BALANCE        PIC S9(07)V99  COMP-3
003300                                 VALUE +10000.00.
003400     05  WS-CHARGE-RATE          PIC SV9(04)    COMP-3
003500                                 VALUE +.0125.
003600     05  WS-MIN-PAYMENT          PIC S9(05)V99  COMP-3            REQ1146
003700                                 VALUE +25.00.                    REQ1146
003800     05  WS-WINTER-RATE          PIC SV9(02)    COMP-3
003900                                 VALUE +.90.
004000 01  WS-WORK-FIELDS.
004100     05  WS-MONTHS               PIC S9(03)     COMP-3.
004200         88  WS-NO-MONTHS-GIVEN  VALUE ZERO.
004300     05  WS-MAX-MONTHS           PIC S9(03)     COMP-3.
004400     05  WS-TOTAL                PIC S9(09)V99  COMP-3.
004500     05  WS-REMAINDER            PIC S9(09)V99  COMP-3.
004600     05  WS-FULL-MONTHS          PIC S9(03)     COMP-3.
004700     05  WS-PAID                 PIC S9(09)V99  COMP-3.
004800 LINKAGE SECTION.
004900     COPY CDPLNREC.
005000 PROCEDURE DIVISION USING PL-PLAN-AREA.
005100******************************************************************
005200 0000-MAIN.
005300     PERFORM 1000-CHECK-BALANCE THRU 1000-EXIT.
005400     IF PL-PLAN-MADE
005500         PERFORM 2000-SET-MONTHS   THRU 2000-EXIT
005600         PERFORM 3000-ADD-CHARGE   THRU 3000-EXIT                 REQ0588
005700         PERFORM 4000-SPLIT-TOTAL  THRU 4000-EXIT
005800         PERFORM 5000-LAST-PAYMENT THRU 5000-EXIT
005900     END-IF.
006000     GOBACK.
006100*----------------------------------------------------------------*
006200*  NOTHING OWED: NO PLAN. A SMALL BALANCE IS PAID IN FULL.       *
006300*----------------------------------------------------------------*
006400 1000-CHECK-BALANCE.
006500     INITIALIZE PL-OUTPUT WS-WORK-FIELDS.
006600     SET PL-PLAN-MADE TO TRUE.
006700     IF PL-BALANCE NOT > ZERO
006800         SET PL-NO-BALANCE TO TRUE
006900         GO TO 1000-EXIT
007000     END-IF.
007100     IF PL-BALANCE < WS-SMALL-BALANCE
007200         SET PL-PAY-IN-FULL TO TRUE
007300         MOVE 1          TO PL-MONTHS
007400         MOVE PL-BALANCE TO PL-PAYMENT
007500                            PL-LAST-PAYMENT
007600     END-IF.
007700 1000-EXIT.
007800     EXIT.
007900*----------------------------------------------------------------*
008000*  HOW MANY MONTHS. NONE ASKED FOR MEANS 12.                     *
008100*----------------------------------------------------------------*
008200 2000-SET-MONTHS.
008300     MOVE PL-MONTHS-REQ TO WS-MONTHS.
008400     IF WS-NO-MONTHS-GIVEN
008500         MOVE 12 TO WS-MONTHS
008600     END-IF.
008700     MOVE 24 TO WS-MAX-MONTHS.
008800     IF PL-BALANCE > WS-LARGE-BALANCE                             REQ0731
008900         MOVE 36 TO WS-MAX-MONTHS                                 REQ0731
009000     END-IF.                                                      REQ0731
009100     IF WS-MONTHS > WS-MAX-MONTHS
009200         MOVE WS-MAX-MONTHS TO WS-MONTHS
009300     END-IF.
009400*    PER PHONE CALL 02/26. DO NOT REMOVE.                         REQ0902
009500     IF PL-OFFICE-CD = '14' AND WS-MONTHS = 12                    REQ0902
009600         MOVE 11 TO WS-MONTHS                                     REQ0902
009700     END-IF.                                                      REQ0902
009800 2000-EXIT.
009900     EXIT.
010000*----------------------------------------------------------------*
010100*  THE CHARGE IS A PERCENT OF THE BALANCE.                       *
010200*----------------------------------------------------------------*
010300 3000-ADD-CHARGE.                                                 REQ0588
010400     COMPUTE PL-CHARGE = PL-BALANCE * WS-CHARGE-RATE.             REQ0588
010500     ADD PL-BALANCE PL-CHARGE GIVING WS-TOTAL.                    REQ0588
010600 3000-EXIT.                                                       REQ0588
010700     EXIT.                                                        REQ0588
010800*----------------------------------------------------------------*
010900*  EVERY PAYMENT, THE LAST ONE TOO, IS 10.00 OR MORE.            *
011000*----------------------------------------------------------------*
011100 4000-SPLIT-TOTAL.
011200     DIVIDE WS-TOTAL BY WS-MONTHS GIVING PL-PAYMENT.
011300     IF PL-PAYMENT < WS-MIN-PAYMENT
011400         MOVE WS-MIN-PAYMENT TO PL-PAYMENT
011500         DIVIDE WS-TOTAL BY WS-MIN-PAYMENT GIVING WS-MONTHS
011600             REMAINDER WS-REMAINDER
011700         IF WS-REMAINDER > ZERO
011800             ADD 1 TO WS-MONTHS
011900         END-IF
012000     END-IF.
012100 4000-EXIT.
012200     EXIT.
012300*----------------------------------------------------------------*
012400*  WINTER RELIEF: DECEMBER TO FEBRUARY, PAY 90 PERCENT.          *
012500*----------------------------------------------------------------*
012600 4500-WINTER-RELIEF.                                              REQ0417
012700     COMPUTE PL-PAYMENT ROUNDED =                                 REQ0417
012800             PL-PAYMENT * WS-WINTER-RATE.                         REQ0417
012900 4500-EXIT.                                                       REQ0417
013000     EXIT.                                                        REQ0417
013100*----------------------------------------------------------------*
013200*  THE LAST PAYMENT TAKES WHAT THE OTHERS LEAVE.                 *
013300*----------------------------------------------------------------*
013400 5000-LAST-PAYMENT.
013500     MOVE WS-MONTHS TO PL-MONTHS.
013600     SUBTRACT 1 FROM WS-MONTHS GIVING WS-FULL-MONTHS.
013700     MULTIPLY PL-PAYMENT BY WS-FULL-MONTHS GIVING WS-PAID.
013800     SUBTRACT WS-PAID FROM WS-TOTAL GIVING PL-LAST-PAYMENT.
013900 5000-EXIT.
014000     EXIT.
