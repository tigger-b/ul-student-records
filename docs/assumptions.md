# Assumptions: QCA, Progression and Grades

Based on the UL Handbook of Academic Regulations and Procedures 2026/27.

## Grades
- Grades and quality point values (QPV) follow MS 2.5, Table 2.1:
  A1 4.00, A2 3.60, B1 3.20, B2 3.00, B3 2.80, C1 2.60, C2 2.40, C3 2.00, D1 1.60, F 0.00, NG 0.00.
- D1 is a compensating fail: it earns credit.
- F and NG are deficient grades and earn no credit.
- Other grades (I, I2, M, N, P) are not implemented.

## Results
- Each result stores the student ID, module code, credits, grade and semester.
- Credits are stored on the result itself, recording the credits at the time the module was taken.
- Results are stored in data/results.csv in the format:
  studentId,moduleCode,credits,grade,semester
- A grade can be updated (e.g. after a repeat exam). The student, module and semester cannot.

## QCA
- QCA = sum of (QPV × module credits) ÷ total credits attempted.
- F and NG grades count as 0 points but their credits are still included, so they lower the QCA.
- Semester QCA uses only that semester's results. Overall QCA uses all results.
- A student with no results has a QCA of 0.
- Year weightings are not implemented.

## Progression
- Minimum standard: QCA at or above the programme's minimum, with no F or NG grades (AR 1.5.3).
- Minimum QCA by programme type:
  - Undergraduate and taught programmes: 2.00 (StandardProgressionRule)
  - Research (structured PhD) programmes: 3.00 (ResearchProgressionRule)
- Simplified decisions:
  - QCA below the minimum → repeat the year
  - QCA at or above the minimum, but some F/NG grades → repeat those modules
  - Otherwise → progress
- The real handbook gives exam boards more options (repeat a semester,
  link-in repeats, enrolment terminated), limits annual repeats to a set number
  of modules, and requires a residual QCA of 2.00 for repeats. These are not implemented.

## Exam boards
- An exam board reviews every student given to it, using one progression rule for all of them.
- Students with no results are skipped, rather than being told to repeat the year.

## Award classification
- Bachelor's thresholds from MS 2.6.2: First 3.30, 2.1 2.90, 2.2 2.50, Third 2.00.
- Below 2.00 means no award.
- Only the final QCA is checked. The handbook also requires full credits in all
  modules, and allows exam boards to consider students within 0.10 of a higher
  classification. These are not implemented.