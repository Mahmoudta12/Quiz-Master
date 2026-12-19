# دليل الفريق (6 أفراد) – QuizMaster

المشروع متقسم على 6 أجزاء. كل واحد ليه ملفات واضحة وجزء من الـ OOP يشرحه للدكتور،
وكل جزء بيرتبط بقسم من خطة الكورس (Classes / Abstraction / Encapsulation / Inheritance / Polymorphism / Swing).

| # | العضو | الجزء | الملفات (داخل `src/quizapp`) | الـ OOP اللي يشرحه |
|---|-------|-------|------------------------------|-------------------|
| 1 | عضو 1 | المستخدمين وتسجيل الدخول | `model/User, Admin, Instructor, Student` · `service/AuthService` · `ui/LoginFrame, UsersPage` | **Encapsulation + Inheritance**: الحقول private، الباسورد متشفر SHA-256، 3 أدوار بترث من `User` |
| 2 | عضو 2 | محرك الأسئلة | `model/Question, MCQQuestion, TrueFalseQuestion, ShortAnswerQuestion` · `ui/QuestionDialog` | **Abstraction + Polymorphism**: `Question` abstract، كل نوع بيطبق `isCorrect()` بطريقته |
| 3 | عضو 3 | الكويز والتصحيح والبيانات | `model/Quiz, Attempt, Grader` · `service/QuizService, DataStore, SampleData, ReportExporter` · `Main.java` | **Classes + Java basics**: loops، collections، حفظ/قراءة ملفات، Singleton، تصدير CSV |
| 4 | عضو 4 | هيكل الواجهة والـ Admin | `ui/Theme, Page, BaseDashboard, OverviewPage, AttemptTableModel, ResultsPage, AdminDashboard` | **Swing + Abstraction**: التصميم الموحد، `BaseDashboard` abstract بتورثه 3 داشبوردات |
| 5 | عضو 5 | واجهة المدرّس | `ui/InstructorDashboard, QuizzesPage, QuizEditorDialog` | **Swing**: الجداول، الـ dialogs، الـ layouts، ربط الواجهة بالـ services |
| 6 | عضو 6 | واجهة الطالب والامتحان | `ui/StudentDashboard, AvailableQuizzesPage, MyResultsPage, QuizTakingDialog, ResultDialog, AttemptReviewDialog, ScoreRing` | **Swing + Events**: التايمر `javax.swing.Timer`، الـ listeners، الرسم المخصص (ScoreRing) |

> لو عايزين توازن أكتر: عضو 2 خفيف شوية، فممكن ياخد معاه `ReportExporter` أو الـ `SelfTest`.

## ازاي تشغلوه
1. نزّلوا JDK 11 أو أحدث.
2. اضغطوا مرتين على `run.bat` (ويندوز) أو شغّلوا `java -jar QuizMaster.jar`.
3. حسابات التجربة: `admin / admin123` · `instructor / teach123` · `student / stud123`.
4. لو عايزين تبدأوا من الأول امسحوا فولدر `data`.

## سيناريو العرض على الدكتور (حوالي 10 دقايق)
1. **عضو 1:** شاشة الدخول → تسجيل طالب جديد → Admin يضيف مستخدم (يوريهم إن الأدوار مختلفة).
2. **عضو 5 + 2:** دخول كمدرّس → New quiz → إضافة سؤال MCQ وسؤال True/False وسؤال Short Answer → Publish.
3. **عضو 6:** دخول كطالب → Start → حل بعض الأسئلة، يوري الـ navigator والتايمر → Submit → النتيجة → Review.
4. **عضو 3:** دخول كمدرّس → Results → الإحصائيات → Export CSV وفتحه في Excel.
5. **عضو 4:** يتكلم عن التصميم الموحد (`Theme`) وإزاي 3 داشبوردات اتبنوا من `BaseDashboard` واحد.
6. **الكل:** يوروا الـ class diagram من الـ README ويقولوا فين كل مفهوم OOP.

## أسئلة متوقعة من الدكتور
* **ليه `Question` abstract؟** لإن مفيش سؤال "عام"، ولازم كل نوع يحدد الإجابة الصح بنفسه.
* **فين الـ polymorphism؟** `Grader.score` والـ `QuizTakingDialog` بيتعاملوا مع `Question` بس، ومفيش `if` على نوع السؤال.
* **فين الـ encapsulation؟** كل الحقول private، والـ setters بتتحقق من القيم (مثلاً الباسورد 4 حروف على الأقل، النقاط من 1 لـ 100).
* **ازاي البيانات بتتحفظ؟** `DataStore` بيعمل Serialization لملف `data/quizapp.dat` بعد كل تعديل.
* **ليه Singleton؟** عشان كل الشاشات تشتغل على نفس نسخة البيانات.

## أفكار لو عايزين تزودوا
* تعدد الإجابات (checkbox) كنوع سؤال رابع: كلاس جديد `extends Question` من غير ما تعدلوا `Grader` (دي أحسن إثبات للـ polymorphism).
* ترتيب الأسئلة عشوائي لكل طالب.
* Dark mode من `Theme`.
