000100******************************************************************
000200*  CDREQREC - ONE REQUEST FOR COPIES. MADE UP FOR TRAINING.      *
000300******************************************************************
000400 01  RQ-REQUEST.
000500     05  RQ-OFFICE-CD            PIC X(02).
000600     05  RQ-PAGES                PIC 9(04).
000700     05  RQ-DEPOSIT              PIC S9(05)V99  COMP-3.
000800     05  RQ-PAGE-RATE            PIC SV9(03)    COMP-3.
000900     05  RQ-STATUS-CD            PIC X(02).
001000         88  RQ-NEW                  VALUE '00'.
001100         88  RQ-PAID                 VALUE '10'.
