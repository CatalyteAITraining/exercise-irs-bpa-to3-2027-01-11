000100 IDENTIFICATION DIVISION.
000200 PROGRAM-ID.    CDPRI200.
000300******************************************************************
000400*  CDPRI200 - POINTS THAT PUT THE OPEN CASES IN ORDER            *
000500*             (THE CASE WITH THE MOST POINTS IS WORKED FIRST)    *
000600*                                                                *
000700*  TRAINING ROUTINE. THE CASE DESK AND ITS RULE ARE MADE UP.     *
000800*  THIS IS NOT AN IRS RULE, RATE, LIMIT OR PROCEDURE.            *
000900*----------------------------------------------------------------*
001000*  06/12/89  RJM           ORIGINAL                              *
001100*  01/23/95  DKS  REQ0764  POINTS FOR OLD CASES ADDED            *
001200******************************************************************
001300 ENVIRONMENT DIVISION.
001400 DATA DIVISION.
001500 WORKING-STORAGE SECTION.
001600 01  WS-WORK-FIELDS.
001700     05  WS-POINTS               PIC S9(05)     COMP-3.
001800     05  WS-DOLLARS-A-POINT      PIC S9(05)V99  COMP-3
001900                                 VALUE +250.00.
002000 LINKAGE SECTION.
002100 01  PR-PRIORITY-AREA.
002200     05  PR-CASE-NO              PIC 9(06).
002300     05  PR-BALANCE              PIC S9(07)V99  COMP-3.
002400     05  PR-DAYS-OPEN            PIC 9(03).
002500         88  PR-OLD-CASE         VALUE 091 THRU 999.              REQ0764
002600     05  PR-POINTS               PIC 9(02).
002700 PROCEDURE DIVISION USING PR-PRIORITY-AREA.
002800 0000-MAIN.
002900     PERFORM 1000-BALANCE-POINTS THRU 1000-EXIT.
003000     GOBACK.
003100*----------------------------------------------------------------*
003200 1000-BALANCE-POINTS.
003300     MOVE ZERO TO PR-POINTS.
003400     IF PR-BALANCE NOT > ZERO
003500         GO TO 1000-EXIT
003600     END-IF.
003700     DIVIDE PR-BALANCE BY WS-DOLLARS-A-POINT
003800         GIVING WS-POINTS.
003900     IF PR-OLD-CASE                                               REQ0764
004000         ADD 10 TO WS-POINTS                                      REQ0764
004100     END-IF.                                                      REQ0764
004200     MOVE WS-POINTS TO PR-POINTS.
004300 1000-EXIT.
004400     EXIT.
