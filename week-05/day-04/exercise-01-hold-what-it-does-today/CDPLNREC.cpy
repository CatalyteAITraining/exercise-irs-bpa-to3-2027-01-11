000100******************************************************************
000200*  CDPLNREC - PAYMENT PLAN AREA, PASSED TO CDPLN100              *
000300******************************************************************
000400 01  PL-PLAN-AREA.
000500     05  PL-INPUT.
000600         10  PL-CASE-NO          PIC 9(06).
000700         10  PL-OFFICE-CD        PIC X(02).
000800         10  PL-BALANCE          PIC S9(07)V99  COMP-3.
000900         10  PL-MONTHS-REQ       PIC 9(02).
001000     05  PL-OUTPUT.
001100         10  PL-STATUS-CD        PIC X(02).
001200             88  PL-PLAN-MADE            VALUE '00'.
001300             88  PL-NO-BALANCE           VALUE '10'.
001400             88  PL-PAY-IN-FULL          VALUE '20'.
001500         10  PL-MONTHS           PIC 9(02).
001600         10  PL-CHARGE           PIC S9(07)V99  COMP-3.
001700         10  PL-PAYMENT          PIC S9(09)V99  COMP-3.
001800         10  PL-LAST-PAYMENT     PIC S9(09)V99  COMP-3.
