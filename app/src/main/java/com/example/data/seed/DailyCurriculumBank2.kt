package com.example.data.seed

import com.example.domain.model.MistakeCategory
import com.example.domain.model.SurvivalPhrase

object DailyCurriculumBank2 {

    // ==================== IMMIGRATION: 20 Words + 20 Daily Sentences ====================
    private val immigrationWords = listOf(
        word("im_w_01", "여권", "여권", "Yeo-gwon", "Passport", "পাসপোর্ট", "Immigration", MistakeCategory.SURVIVAL, "Always carry a photo or copy of your passport."),
        word("im_w_02", "비자", "비자", "Bi-ja", "Visa", "ভিসা", "Immigration", MistakeCategory.SURVIVAL, "D-2 is the standard student visa."),
        word("im_w_03", "외국인등록증", "외국인등록증", "Oe-gu-gin-deung-nok-jjeung", "Alien Registration Card (ARC)", "বিদেশি নিবন্ধন কার্ড (ARC)", "Immigration", MistakeCategory.SURVIVAL, "Required for bank accounts and Korean phone plans."),
        word("im_w_04", "출입국외국인청", "출입국", "Chu-rip-guk-oe-gu-gin-cheong", "Immigration Office", "ইমিগ্রেশন অফিস", "Immigration", MistakeCategory.SURVIVAL, "Book via HiKorea before visiting."),
        word("im_w_05", "예약", "예약", "Ye-yak", "Reservation / Appointment", "অ্যাপয়েন্টমেন্ট / বুকিং", "Immigration", MistakeCategory.SURVIVAL, "Walk-ins are rarely accepted without an appointment."),
        word("im_w_06", "서류", "서류", "Seo-ryu", "Documents / Paperwork", "কাগজপত্র / ডকুমেন্ট", "Immigration", MistakeCategory.SURVIVAL, "Print documents in advance before your visit."),
        word("im_w_07", "신청서", "신청서", "Sin-cheong-seo", "Application form", "আবেদনপত্র", "Immigration", MistakeCategory.SURVIVAL, "Integrated Application Form (통합신청서)."),
        word("im_w_08", "재학증명서", "재학증명서", "Jae-hak-jeung-myeong-seo", "Certificate of Enrollment", "ছাত্রত্ব সনদ", "Immigration", MistakeCategory.SURVIVAL, "Printed from university kiosks or portal."),
        word("im_w_09", "계약서", "계약서", "Gye-yak-seo", "Housing / Lease contract", "বাসা ভাড়ার চুক্তিপত্র", "Immigration", MistakeCategory.SURVIVAL, "Proof of residence required for ARC."),
        word("im_w_10", "주소", "주소", "Ju-so", "Address", "ঠিকানা", "Immigration", MistakeCategory.SURVIVAL, "Report address changes within 14 days!"),
        word("im_w_11", "연장", "연장", "Yeon-jang", "Extension (visa)", "মেয়াদ বৃদ্ধি (এক্সটেনশন)", "Immigration", MistakeCategory.SURVIVAL, "Apply up to 4 months before expiry."),
        word("im_w_12", "신고", "신고", "Sin-go", "Official report / declaration", "অফিসিয়াল রিপোর্ট / ঘোষণা", "Immigration", MistakeCategory.SURVIVAL, "체류지 변경 신고 = change of address report."),
        word("im_w_13", "수수료", "수수료", "Su-su-ryo", "Processing fee", "প্রসেসিং ফি", "Immigration", MistakeCategory.NUMBERS, "Government stamp fees are often paid at the office ATM."),
        word("im_w_14", "도장", "도장", "Do-jang", "Stamp / Seal", "সিল / স্ট্যাম্প", "Immigration", MistakeCategory.SURVIVAL, "Or use 서명 (signature)."),
        word("im_w_15", "서명", "서명", "Seo-myeong", "Signature", "স্বাক্ষর", "Immigration", MistakeCategory.SURVIVAL, "Match your passport signature."),
        word("im_w_16", "지문", "지문", "Ji-mun", "Fingerprint", "আঙুলের ছাপ", "Immigration", MistakeCategory.SURVIVAL, "Registered when applying for ARC."),
        word("im_w_17", "사진", "사진", "Sa-jin", "ID Photo", "পাসপোর্ট সাইজ ছবি", "Immigration", MistakeCategory.SURVIVAL, "White background 3.5cm x 4.5cm photo."),
        word("im_w_18", "통장", "통장", "Tong-jang", "Bankbook / Bank account", "ব্যাংক অ্যাকাউন্ট", "Immigration", MistakeCategory.SURVIVAL, "You can open a full account once ARC arrives."),
        word("im_w_19", "만료일", "만료일", "Man-nyo-il", "Expiration date", "মেয়াদ শেষের তারিখ", "Immigration", MistakeCategory.NUMBERS, "Check both visa and ARC expiry dates regularly."),
        word("im_w_20", "번호표", "번호표", "Beon-ho-pyo", "Waiting queue ticket", "সিরিয়াল টোকেন নম্বর", "Immigration", MistakeCategory.NUMBERS, "Watch the screen for your counter number."),
    )

    private val immigrationSentences = listOf(
        sentence("phrase_imm_1", "외국인등록증 신청하러 왔어요", "외국인등록증 신청해", "Oe-gu-gin-deung-nok-jjeung sin-cheong-ha-reo wa-sseo-yo", "I came to apply for my Alien Registration Card (ARC)", "আমি বিদেশি নিবন্ধন কার্ড (ARC) আবেদন করতে এসেছি", "Immigration", MistakeCategory.SURVIVAL, "Apply within 90 days of entry into South Korea."),
        sentence("phrase_imm_2", "여권 여기 있습니다", "여권 여기 있어", "Yeo-gwon yeo-gi it-sseum-ni-da", "Here is my passport", "এই নিন আমার পাসপোর্ট", "Immigration", MistakeCategory.HONORIFICS, "Always hand official documents with both hands."),
        sentence("phrase_imm_3", "예약 확인해 주세요", "예약 확인해 줘", "Ye-yak hwa-gin-hae ju-se-yo", "Please check my reservation", "দয়া করে আমার অ্যাপয়েন্টমেন্ট যাচাই করুন", "Immigration", MistakeCategory.SURVIVAL, "HiKorea printout speeds up check-in."),
        sentence("im_s_04", "비자 연장하러 왔습니다", "비자 연장하러 왔어", "Bi-ja yeon-jang-ha-reo wat-sseum-ni-da", "I came to extend my visa", "আমি ভিসা নবায়ন করতে এসেছি", "Immigration", MistakeCategory.HONORIFICS, "Bring updated bank balance & enrollment certificate."),
        sentence("im_s_05", "주소 변경 신고하려고요", "주소 바꿨어", "Ju-so byeon-gyeong sin-go-ha-ryeo-go-yo", "I want to report a change of address", "আমি ঠিকানা পরিবর্তনের তথ্য জানাতে চাই", "Immigration", MistakeCategory.SURVIVAL, "Must be done within 14 days at Immigration or 주민센터."),
        sentence("im_s_06", "서류 다 가져왔어요", "서류 다 가져왔어", "Seo-ryu da ga-jyeo-wa-sseo-yo", "I brought all the documents", "আমি সব কাগজপত্র নিয়ে এসেছি", "Immigration", MistakeCategory.SURVIVAL, "Confirm checklist items before stepping up."),
        sentence("im_s_07", "이 서류가 필요해요?", "이 서류 필요해?", "I seo-ryu-ga pi-ryo-hae-yo?", "Is this document required?", "এই কাগজটি কি লাগবে?", "Immigration", MistakeCategory.PARTICLES, "Handy when verifying forms."),
        sentence("im_s_08", "어디에 서명해요?", "어디에 서명해?", "Eo-di-e seo-myeong-hae-yo?", "Where do I sign?", "কোথায় স্বাক্ষর করতে হবে?", "Immigration", MistakeCategory.PARTICLES, "Check the 서명란 box on the form."),
        sentence("im_s_09", "수수료는 얼마예요?", "수수료 얼마야?", "Su-su-ryo-neun eol-ma-ye-yo?", "How much is the fee?", "প্রসেসিং ফি কত?", "Immigration", MistakeCategory.NUMBERS, "Usually 35,000 KRW for new ARC issuance."),
        sentence("im_s_10", "카드는 언제 나와요?", "카드 언제 나와?", "Ka-deu-neun eon-je na-wa-yo?", "When will my card be ready?", "কার্ডটি কবে হাতে পাব?", "Immigration", MistakeCategory.SURVIVAL, "Usually takes 2–4 weeks by pickup or mail."),
        sentence("im_s_11", "우편으로 받을 수 있어요?", "우편으로 받을 수 있어?", "U-pyeo-neu-ro ba-deul su i-sseo-yo?", "Can I receive it by mail?", "আমি কি ডাকযোগে (পোস্টে) কার্ড পেতে পারি?", "Immigration", MistakeCategory.PARTICLES, "Postal delivery saves a second trip to Immigration."),
        sentence("im_s_12", "지문 등록은 어디서 해요?", "지문 어디서 찍어?", "Ji-mun deung-no-geun eo-di-seo hae-yo?", "Where do I register fingerprints?", "আঙুলের ছাপ কোথায় দিতে হবে?", "Immigration", MistakeCategory.SURVIVAL, "Usually at a designated booth in the lobby."),
        sentence("im_s_13", "아르바이트 허가 받고 싶어요", "알바 허가 받고 싶어", "A-reu-ba-i-teu heo-ga bat-kko si-peo-yo", "I want to get part-time work permission", "আমি পার্ট-টাইম কাজের অনুমতি নিতে চাই", "Immigration", MistakeCategory.SURVIVAL, "Mandatory for D-2 students before part-time jobs."),
        sentence("im_s_14", "복사기가 어디에 있어요?", "복사기 어디 있어?", "Bok-sa-gi-ga eo-di-e i-sseo-yo?", "Where is the copy machine?", "ফটোকপি মেশিন কোথায় আছে?", "Immigration", MistakeCategory.PARTICLES, "Every immigration office has a copy/photo kiosk."),
        sentence("im_s_15", "통장 개설하러 왔습니다", "통장 만들러 왔어", "Tong-jang gae-seol-ha-reo wat-sseum-ni-da", "I came to open a bank account", "আমি ব্যাংক অ্যাকাউন্ট খুলতে এসেছি", "Immigration", MistakeCategory.HONORIFICS, "Bring ARC, passport, and student ID to campus bank."),
        sentence("im_s_16", "재학증명서 여기 있습니다", "재학증명서 여기 있어", "Jae-hak-jeung-myeong-seo yeo-gi it-sseum-ni-da", "Here is my enrollment certificate", "এই নিন আমার ছাত্রত্ব সনদ", "Immigration", MistakeCategory.HONORIFICS, "Keep a fresh copy printed within 30 days."),
        sentence("im_s_17", "전화번호가 바뀌었어요", "전화번호 바뀌었어", "Jeon-hwa-beon-ho-ga ba-kkwi-eo-sseo-yo", "My phone number has changed", "আমার ফোন নম্বর পরিবর্তন হয়েছে", "Immigration", MistakeCategory.SURVIVAL, "Update your number with Immigration and bank."),
        sentence("im_s_18", "여권 사본도 드릴까요?", "여권 사본도 줄까?", "Yeo-gwon sa-bon-do deu-ril-kka-yo?", "Should I give a passport copy too?", "পাসপোর্টের ফটোকপিও কি দেব?", "Immigration", MistakeCategory.HONORIFICS, "Having extra copies saves time."),
        sentence("im_s_19", "몇 번 창구로 가야 해요?", "몇 번 창구야?", "Myeot beon chang-gu-ro ga-ya hae-yo?", "Which counter number should I go to?", "কত নম্বর কাউন্টারে যেতে হবে?", "Immigration", MistakeCategory.NUMBERS, "창구 = service window / counter."),
        sentence("im_s_20", "1345 안내센터에 전화해 보세요", "1345에 전화해 봐", "Il-sam-sa-o an-nae-sen-teo-e jeon-hwa-hae bo-se-yo", "Try calling the 1345 Foreigner Helpline", "১৩৪৫ হেল্পলাইনে কল করে দেখুন", "Immigration", MistakeCategory.NUMBERS, "1345 offers free English & multilingual immigration help."),
    )

    // ==================== CAMPUS: 20 Words + 20 Daily Sentences ====================
    private val campusWords = listOf(
        word("cp_w_01", "대학교", "대학교", "Dae-hak-gyo", "University", "বিশ্ববিদ্যালয়", "Campus", MistakeCategory.SURVIVAL, "학생증 = university student ID card."),
        word("cp_w_02", "교수님", "교수님", "Gyo-su-nim", "Professor", "প্রফেসর / অধ্যাপক", "Campus", MistakeCategory.HONORIFICS, "Always attach -님! Never call a professor by name alone."),
        word("cp_w_03", "수업", "수업", "Su-eop", "Class / Lecture", "ক্লাস / লেকচার", "Campus", MistakeCategory.SURVIVAL, "수업 시간 = class time."),
        word("cp_w_04", "도서관", "도서관", "Do-seo-gwan", "Library", "লাইব্রেরি", "Campus", MistakeCategory.SURVIVAL, "Tap student ID or app QR to reserve study seats."),
        word("cp_w_05", "강의실", "강의실", "Gang-ui-sil", "Lecture room", "ক্লাসরুম / লেকচার রুম", "Campus", MistakeCategory.SURVIVAL, "Check building + room number on syllabus."),
        word("cp_w_06", "기숙사", "기숙사", "Gi-suk-sa", "Dormitory", "ডরমিটরি / হল", "Campus", MistakeCategory.SURVIVAL, "사감실 = dorm management office."),
        word("cp_w_07", "과제", "과제", "Gwa-je", "Assignment / Homework", "অ্যাসাইনমেন্ট", "Campus", MistakeCategory.SURVIVAL, "Also called 숙제 or 레포트."),
        word("cp_w_08", "시험", "시험", "Si-heom", "Exam / Test", "পরীক্ষা", "Campus", MistakeCategory.SURVIVAL, "중간고사 (midterm), 기말고사 (finals)."),
        word("cp_w_09", "발표", "발표", "Bal-pyo", "Presentation", "প্রেজেন্টেশন", "Campus", MistakeCategory.SURVIVAL, "Team presentations (조별 과제) are common."),
        word("cp_w_10", "연구실", "연구실", "Yeon-gu-sil", "Lab / Professor's office", "ল্যাব / প্রফেসরের অফিস", "Campus", MistakeCategory.SURVIVAL, "Knock and bow slightly before entering."),
        word("cp_w_11", "장학금", "장학금", "Jang-hak-geum", "Scholarship", "বৃত্তি / স্কলারশিপ", "Campus", MistakeCategory.SURVIVAL, "Keep GPA requirements in mind for renewals."),
        word("cp_w_12", "수강신청", "수강신청", "Su-gang-sin-cheong", "Course registration", "কোর্স রেজিস্ট্রেশন", "Campus", MistakeCategory.SURVIVAL, "Happens rapidly online at exact start second!"),
        word("cp_w_13", "성적", "성적", "Seong-jeok", "Grades / GPA", "রেজাল্ট / গ্রেড", "Campus", MistakeCategory.SURVIVAL, "성적표 = academic transcript."),
        word("cp_w_14", "학식", "학식", "Hak-sik", "Campus cafeteria food", "ক্যাম্পাস ক্যান্টিন খাবার", "Campus", MistakeCategory.SURVIVAL, "Short for 학생식당 — affordable meals for students."),
        word("cp_w_15", "동아리", "동아리", "Dong-a-ri", "Student club", "স্টুডেন্ট ক্লাব", "Campus", MistakeCategory.SURVIVAL, "Great way to make Korean friends."),
        word("cp_w_16", "노트북", "노트북", "No-teu-buk", "Laptop", "ল্যাপটপ", "Campus", MistakeCategory.SURVIVAL, "In Korean, 노트북 means laptop (not paper notebook!)."),
        word("cp_w_17", "프린터", "프린터", "Peu-rin-teo", "Printer", "প্রিন্টার", "Campus", MistakeCategory.SURVIVAL, "Libraries have self-service print kiosks."),
        word("cp_w_18", "와이파이", "와이파이", "Wa-i-pa-i", "Wi-Fi", "ওয়াই-ফাই", "Campus", MistakeCategory.SURVIVAL, "Most campuses offer Eduroam or student Wi-Fi."),
        word("cp_w_19", "방학", "방학", "Bang-hak", "School vacation", "সেমিস্টার ছুটি", "Campus", MistakeCategory.SURVIVAL, "여름방학 (summer), 겨울방학 (winter)."),
        word("cp_w_20", "졸업", "졸업", "Jo-reop", "Graduation", "গ্র্যাজুয়েশন / স্নাতক", "Campus", MistakeCategory.SURVIVAL, "졸업 축하합니다 = Congratulations on graduating!"),
    )

    private val campusSentences = listOf(
        sentence("phrase_campus_1", "교수님, 안녕하세요", "교수님, 안녕하세요", "Gyo-su-nim, an-nyeong-ha-se-yo", "Hello, Professor", "হ্যালো, প্রফেসর", "Campus", MistakeCategory.HONORIFICS, "Never use 반말 with professors; bow 30°."),
        sentence("phrase_campus_2", "질문이 있습니다", "질문 있어", "Jil-mu-ni it-sseum-ni-da", "I have a question", "আমার একটি প্রশ্ন আছে", "Campus", MistakeCategory.HONORIFICS, "Formal -습니다 ending suits classrooms and labs."),
        sentence("phrase_campus_3", "도서관이 몇 층이에요?", "도서관 몇 층이야?", "Do-seo-gwa-ni myeot cheung-i-e-yo?", "Which floor is the library on?", "লাইব্রেরি কত তলায়?", "Campus", MistakeCategory.NUMBERS, "Floors use Sino-Korean numbers (1층, 2층)."),
        sentence("cp_s_04", "교수님, 잠깐 시간 괜찮으세요?", "선생님, 시간 괜찮아요?", "Gyo-su-nim, jam-kkan si-gan gwaen-cha-neu-se-yo?", "Professor, do you have a brief moment?", "প্রফেসর, আপনার কি একটু সময় হবে?", "Campus", MistakeCategory.HONORIFICS, "Polite way to request office-hour help."),
        sentence("cp_s_05", "과제 마감일이 언제예요?", "과제 마감 언제야?", "Gwa-je ma-ga-mi-ri eon-je-ye-yo?", "When is the assignment deadline?", "অ্যাসাইনমেন্ট জমা দেওয়ার শেষ তারিখ কবে?", "Campus", MistakeCategory.SURVIVAL, "마감일 = deadline."),
        sentence("cp_s_06", "이 부분 다시 설명해 주세요", "여기 다시 설명해 줘", "I bu-bun da-si seol-myeong-hae ju-se-yo", "Please explain this part again", "দয়া করে এই অংশটুকু আবার বুঝিয়ে দিন", "Campus", MistakeCategory.HONORIFICS, "Helpful during lectures or lab meetings."),
        sentence("cp_s_07", "오늘 결석해서 죄송합니다", "오늘 못 가서 미안해", "O-neul gyeol-seok-hae-seo joe-song-ham-ni-da", "I am sorry for being absent today", "আজ অনুপস্থিত থাকার জন্য দুঃখিত", "Campus", MistakeCategory.HONORIFICS, "Email professors before missing class if sick."),
        sentence("cp_s_08", "강의실이 어디에 있어요?", "강의실 어디야?", "Gang-ui-si-ri eo-di-e i-sseo-yo?", "Where is the lecture room?", "লেকচার রুমটি কোথায়?", "Campus", MistakeCategory.PARTICLES, "Helpful during the first week of semester."),
        sentence("cp_s_09", "와이파이 비밀번호가 뭐예요?", "와이파이 비번 뭐야?", "Wa-i-pa-i bi-mil-beon-ho-ga mwo-ye-yo?", "What is the Wi-Fi password?", "ওয়াই-ফাই পাসওয়ার্ড কী?", "Campus", MistakeCategory.SURVIVAL, "비밀번호 is often shortened to 비번."),
        sentence("cp_s_10", "여기서 프린트할 수 있어요?", "여기서 프린트 돼?", "Yeo-gi-seo peu-rin-teu-hal su i-sseo-yo?", "Can I print here?", "এখানে কি প্রিন্ট করা যাবে?", "Campus", MistakeCategory.PARTICLES, "Most campus print shops accept T-money or card."),
        sentence("cp_s_11", "같이 점심 먹으러 갈래요?", "같이 점심 먹을래?", "Ga-chi jeom-sim meo-geu-reo gal-lae-yo?", "Would you like to get lunch together?", "একসাথে দুপুরের খাবার খেতে যাবেন?", "Campus", MistakeCategory.SURVIVAL, "Great ice-breaker with labmates!"),
        sentence("cp_s_12", "우리 조별 과제 언제 만나요?", "조모임 언제 해?", "U-ri jo-byeol gwa-je eon-je man-na-yo?", "When shall we meet for our group project?", "গ্রুপ প্রজেক্টের জন্য আমরা কখন বসব?", "Campus", MistakeCategory.SURVIVAL, "Korean students coordinate meetings via KakaoTalk."),
        sentence("cp_s_13", "시험 범위가 어디까지예요?", "시험 범위 어디까지야?", "Si-heom beom-wi-ga eo-di-kka-ji-ye-yo?", "What does the exam cover up to?", "পরীক্ষার সিলেবাস কতটুকু?", "Campus", MistakeCategory.PARTICLES, "Ask before midterms and finals."),
        sentence("cp_s_14", "이메일 보냈습니다", "이메일 보냈어", "I-me-il bo-nae-sseum-ni-da", "I have sent you an email", "আমি আপনাকে ইমেইল পাঠিয়েছি", "Campus", MistakeCategory.HONORIFICS, "Always open professor emails with student ID & name."),
        sentence("cp_s_15", "학생식당 오늘 메뉴 뭐예요?", "학식 오늘 뭐야?", "Hak-sik o-neul me-nyu mwo-ye-yo?", "What is on the campus cafeteria menu today?", "আজ ক্যান্টিনের মেনু কী?", "Campus", MistakeCategory.SURVIVAL, "Most universities post daily menus on campus apps."),
        sentence("cp_s_16", "기숙사 문 몇 시에 닫아요?", "기숙사 통금 몇 시야?", "Gi-suk-sa mun myeot si-e da-da-yo?", "What time does the dorm close?", "ডরমিটরির গেট কয়টায় বন্ধ হয়?", "Campus", MistakeCategory.NUMBERS, "Check dorm curfew (통금) rules early."),
        sentence("cp_s_17", "선배님, 감사합니다!", "선배, 고마워!", "Seon-bae-nim, gam-sa-ham-ni-da!", "Thank you, Senior!", "ধন্যবাদ, সিনিয়র!", "Campus", MistakeCategory.HONORIFICS, "Add -님 to 선배 for respect."),
        sentence("cp_s_18", "도서관 자리 예약했어요?", "도서관 자리 잡았어?", "Do-seo-gwan ja-ri ye-yak-hae-sseo-yo?", "Did you book a library seat?", "লাইব্রেরিতে সিট বুক করেছেন?", "Campus", MistakeCategory.SURVIVAL, "Required before sitting in reading rooms."),
        sentence("cp_s_19", "한국어 공부 도와주셔서 감사해요", "한국어 도와줘서 고마워", "Han-gu-geo gong-bu do-wa-ju-syeo-seo gam-sa-hae-yo", "Thank you for helping me study Korean", "কোরিয়ান শেখায় সাহায্য করার জন্য ধন্যবাদ", "Campus", MistakeCategory.HONORIFICS, "Warm expression for language partners."),
        sentence("cp_s_20", "수업 잘 들었습니다!", "수업 잘 들었어!", "Su-eop jal deu-reo-sseum-ni-da!", "Thank you for the great class!", "ক্লাসটি খুব ভালো ছিল, ধন্যবাদ!", "Campus", MistakeCategory.HONORIFICS, "Polite closing when leaving a small seminar."),
    )

    // ==================== EMERGENCY: 20 Words + 20 Daily Sentences ====================
    private val emergencyWords = listOf(
        word("em_w_01", "병원", "병원", "Byeong-won", "Hospital / Clinic", "হাসপাতাল / ক্লিনিক", "Emergency", MistakeCategory.SURVIVAL, "내과 = internal medicine, 치과 = dentist."),
        word("em_w_02", "약국", "약국", "Yak-guk", "Pharmacy", "ফার্মেসি / ওষুধের দোকান", "Emergency", MistakeCategory.SURVIVAL, "Take prescriptions from clinics to any 약국."),
        word("em_w_03", "약", "약", "Yak", "Medicine", "ওষুধ", "Emergency", MistakeCategory.SURVIVAL, "GS25 sells basic Tylenol & digestive pills 24/7."),
        word("em_w_04", "경찰서", "경찰서", "Gyeong-chal-seo", "Police station", "থানা / পুলিশ স্টেশন", "Emergency", MistakeCategory.SURVIVAL, "Police emergency number in Korea is 112."),
        word("em_w_05", "구급차", "구급차", "Gu-geup-cha", "Ambulance", "অ্যাম্বুলেন্স", "Emergency", MistakeCategory.SURVIVAL, "Call 119 for ambulance or fire emergencies."),
        word("em_w_06", "응급실", "응급실", "Eung-geup-sil", "Emergency room (ER)", "জরুরি বিভাগ", "Emergency", MistakeCategory.SURVIVAL, "Major university hospitals run 24h ERs."),
        word("em_w_07", "열", "열", "Yeol", "Fever", "জ্বর", "Emergency", MistakeCategory.SURVIVAL, "열이 나요 = I have a fever."),
        word("em_w_08", "감기", "감기", "Gam-gi", "Common cold / Flu", "সর্দি-কাশি", "Emergency", MistakeCategory.SURVIVAL, "감기약 = cold medicine."),
        word("em_w_09", "두통", "두통", "Du-tong", "Headache", "মাথাব্যথা", "Emergency", MistakeCategory.SURVIVAL, "Also say 머리가 아파요."),
        word("em_w_10", "복통", "복통", "Bok-tong", "Stomachache", "পেটব্যথা", "Emergency", MistakeCategory.SURVIVAL, "Also say 배가 아파요."),
        word("em_w_11", "알레르기", "알레르기", "Al-le-reu-gi", "Allergy", "অ্যালার্জি", "Emergency", MistakeCategory.SURVIVAL, "State food or medicine allergies clearly."),
        word("em_w_12", "상처", "상처", "Sang-cheo", "Wound / Cut", "ক্ষত / কাটা দাগ", "Emergency", MistakeCategory.SURVIVAL, "연고 = ointment, 반창고 = bandage."),
        word("em_w_13", "화재", "화재", "Hwa-jae", "Fire (emergency)", "আগুন / অগ্নিকাণ্ড", "Emergency", MistakeCategory.SURVIVAL, "Shout 불이야! (Fire!) and dial 119."),
        word("em_w_14", "분실", "분실", "Bun-sil", "Lost item", "হারানো জিনিস", "Emergency", MistakeCategory.SURVIVAL, "분실물 센터 = Lost & Found center."),
        word("em_w_15", "도둑", "도둑", "Do-duk", "Thief", "চোর", "Emergency", MistakeCategory.SURVIVAL, "Korea is very safe, but report theft immediately to 112."),
        word("em_w_16", "보험", "보험", "Bo-heom", "Health insurance", "স্বাস্থ্য বীমা", "Emergency", MistakeCategory.SURVIVAL, "International students are covered under NHIS (건강보험)."),
        word("em_w_17", "의사", "의사", "Ui-sa", "Doctor", "ডাক্তার", "Emergency", MistakeCategory.HONORIFICS, "Address doctors politely as 선생님 or 의사 선생님."),
        word("em_w_18", "간호사", "간호사", "Ga-no-sa", "Nurse", "নার্স", "Emergency", MistakeCategory.SURVIVAL, "Always follow nurse instructions at clinics."),
        word("em_w_19", "위험", "위험", "Wi-heom", "Danger", "বিপদ", "Emergency", MistakeCategory.SURVIVAL, "위험해요! = It's dangerous!"),
        word("em_w_20", "대사관", "대사관", "Dae-sa-gwan", "Embassy", "দূতাবাস / অ্যাম্বাসি", "Emergency", MistakeCategory.SURVIVAL, "Contact your embassy if your passport is lost."),
    )

    private val emergencySentences = listOf(
        sentence("phrase_emg_1", "도와주세요!", "도와줘!", "Do-wa-ju-se-yo!", "Please help me!", "দয়া করে আমাকে সাহায্য করুন!", "Emergency", MistakeCategory.SURVIVAL, "Police: 112 | Ambulance/Fire: 119 | Helpline: 1345."),
        sentence("phrase_emg_2", "병원이 어디예요?", "병원 어디야?", "Byeong-wo-ni eo-di-ye-yo?", "Where is the hospital?", "হাসপাতাল কোথায়?", "Emergency", MistakeCategory.PARTICLES, "Bring your ARC for health insurance coverage."),
        sentence("em_s_03", "구급차를 불러 주세요", "구급차 불러 줘", "Gu-geup-cha-reul bul-leo ju-se-yo", "Please call an ambulance", "দয়া করে অ্যাম্বুলেন্স ডাকুন", "Emergency", MistakeCategory.PARTICLES, "Dial 119 directly if urgent."),
        sentence("em_s_04", "경찰을 불러 주세요", "경찰 불러 줘", "Gyeong-cha-reul bul-leo ju-se-yo", "Please call the police", "দয়া করে পুলিশ ডাকুন", "Emergency", MistakeCategory.PARTICLES, "Dial 112 for police dispatch."),
        sentence("em_s_05", "너무 아파요", "너무 아파", "Neo-mu a-pa-yo", "I am in a lot of pain / very sick", "আমার খুব ব্যথা করছে / অসুস্থ লাগছে", "Emergency", MistakeCategory.SURVIVAL, "Point to where it hurts if needed."),
        sentence("em_s_06", "열이 많이 나요", "열이 많이 나", "Yeo-ri ma-ni na-yo", "I have a high fever", "আমার অনেক জ্বর এসেছে", "Emergency", MistakeCategory.PARTICLES, "Tell the clinic nurse upon check-in."),
        sentence("em_s_07", "머리가 아파요", "머리 아파", "Meo-ri-ga a-pa-yo", "I have a headache", "আমার মাথা ব্যথা করছে", "Emergency", MistakeCategory.PARTICLES, "머리 = head."),
        sentence("em_s_08", "배가 아파요", "배 아파", "Bae-ga a-pa-yo", "My stomach hurts", "আমার পেটে ব্যথা করছে", "Emergency", MistakeCategory.PARTICLES, "배 = stomach / belly."),
        sentence("em_s_09", "약국이 어디에 있어요?", "약국 어디 있어?", "Yak-gu-gi eo-di-e i-sseo-yo?", "Where is the pharmacy?", "ফার্মেসি কোথায় আছে?", "Emergency", MistakeCategory.PARTICLES, "Look for red/blue '약' signs outside clinics."),
        sentence("em_s_10", "감기약 주세요", "감기약 줘", "Gam-gi-yak ju-se-yo", "Please give me cold medicine", "সর্দি-কাশির ওষুধ দিন", "Emergency", MistakeCategory.SURVIVAL, "Pharmacists recommend non-drowsy or nighttime packs."),
        sentence("em_s_11", "진통제 있어요?", "진통제 있어?", "Jin-tong-je i-sseo-yo?", "Do you have painkillers?", "ব্যথানাশক ওষুধ আছে কি?", "Emergency", MistakeCategory.SURVIVAL, "타이레놀 (Tylenol) is also at 24h convenience stores."),
        sentence("em_s_12", "여권을 잃어버렸어요", "여권 잃어버렸어", "Yeo-gwo-neul i-reo-beo-ryeo-sseo-yo", "I lost my passport", "আমি আমার পাসপোর্ট হারিয়ে ফেলেছি", "Emergency", MistakeCategory.PARTICLES, "Report at nearest police box (파출소) then embassy."),
        sentence("em_s_13", "지갑을 잃어버렸어요", "지갑 잃어버렸어", "Ji-ga-beul i-reo-beo-ryeo-sseo-yo", "I lost my wallet", "আমি আমার মানিব্যাগ হারিয়ে ফেলেছি", "Emergency", MistakeCategory.PARTICLES, "Korea's lost112.go.kr tracks found wallets!"),
        sentence("em_s_14", "휴대폰을 잃어버렸어요", "폰 잃어버렸어", "Hyu-dae-po-neul i-reo-beo-ryeo-sseo-yo", "I lost my mobile phone", "আমি আমার মোবাইল ফোন হারিয়ে ফেলেছি", "Emergency", MistakeCategory.PARTICLES, "Ask a subway staff member to check Lost & Found."),
        sentence("em_s_15", "한국어 잘 못해요, 영어 가능하세요?", "영어 할 줄 알아요?", "Han-gu-geo jal mo-tae-yo, yeong-eo ga-neung-ha-se-yo?", "My Korean isn't good, do you speak English?", "আমি কোরিয়ান ভালো পারি না, ইংরেজি বলতে পারেন?", "Emergency", MistakeCategory.SURVIVAL, "Helpful when calling emergency lines or clinics."),
        sentence("em_s_16", "알레르기가 있어요", "알레르기 있어", "Al-le-reu-gi-ga i-sseo-yo", "I have an allergy", "আমার অ্যালার্জি আছে", "Emergency", MistakeCategory.PARTICLES, "땅콩 (peanuts), 해산물 (seafood), 페니실린 (penicillin)."),
        sentence("em_s_17", "건강보험 있어요", "건강보험 있어", "Geon-gang-bo-heom i-sseo-yo", "I have health insurance", "আমার স্বাস্থ্য বীমা আছে", "Emergency", MistakeCategory.SURVIVAL, "Show your ARC at clinic reception for NHIS discount."),
        sentence("em_s_18", "여기서 가장 가까운 병원이 어디예요?", "제일 가까운 병원 어디야?", "Yeo-gi-seo ga-jang ga-kka-un byeong-wo-ni eo-di-ye-yo?", "Where is the nearest hospital from here?", "এখান থেকে সবচেয়ে কাছের হাসপাতাল কোথায়?", "Emergency", MistakeCategory.SURVIVAL, "가장 = most / -est."),
        sentence("em_s_19", "지금 119에 전화해 주세요", "119에 전화해 줘", "Ji-geum il-il-gu-e jeon-hwa-hae ju-se-yo", "Please call 119 right now", "দয়া করে এখনই ১১৯-এ কল করুন", "Emergency", MistakeCategory.NUMBERS, "119 connects medical & fire dispatch with interpreters."),
        sentence("em_s_20", "괜찮아질 거예요, 걱정 마세요", "괜찮을 거야, 걱정 마", "Gwaen-cha-na-jil geo-ye-yo, geok-jeong ma-se-yo", "It will be okay, please don't worry", "সব ঠিক হয়ে যাবে, চিন্তা করবেন না", "Emergency", MistakeCategory.HONORIFICS, "Reassuring words to calm someone in trouble."),
    )

    // ==================== NUMBERS: 20 Words + 20 Daily Sentences ====================
    private val numbersWords = listOf(
        word("nm_w_01", "하나", "하나", "Ha-na", "One (Native Korean)", "এক (কোরিয়ান গণনা)", "Numbers", MistakeCategory.NUMBERS, "Used for counting items, cups, people, hours."),
        word("nm_w_02", "둘", "둘", "Dul", "Two (Native Korean)", "দুই", "Numbers", MistakeCategory.NUMBERS, "Becomes 두 before counters (두 잔, 두 명)."),
        word("nm_w_03", "셋", "셋", "Set", "Three (Native Korean)", "তিন", "Numbers", MistakeCategory.NUMBERS, "Becomes 세 before counters (세 개)."),
        word("nm_w_04", "넷", "넷", "Net", "Four (Native Korean)", "চার", "Numbers", MistakeCategory.NUMBERS, "Becomes 네 before counters (네 명)."),
        word("nm_w_05", "다섯", "다섯", "Da-seot", "Five (Native Korean)", "পাঁচ", "Numbers", MistakeCategory.NUMBERS, "다섯 시 = 5 o'clock."),
        word("nm_w_06", "일", "일", "Il", "One (Sino-Korean)", "এক (তারিখ/টাকা)", "Numbers", MistakeCategory.NUMBERS, "Used for money, minutes, dates, phone numbers, floors."),
        word("nm_w_07", "이", "이", "I", "Two (Sino-Korean)", "দুই", "Numbers", MistakeCategory.NUMBERS, "이층 = 2nd floor, 이월 = February."),
        word("nm_w_08", "삼", "삼", "Sam", "Three (Sino-Korean)", "তিন", "Numbers", MistakeCategory.NUMBERS, "삼천 원 = 3,000 KRW."),
        word("nm_w_09", "오", "오", "O", "Five (Sino-Korean)", "পাঁচ", "Numbers", MistakeCategory.NUMBERS, "오분 = 5 minutes, 오만 원 = 50,000 KRW."),
        word("nm_w_10", "십", "십", "Sip", "Ten (10)", "দশ (১০)", "Numbers", MistakeCategory.NUMBERS, "십 분 = 10 minutes."),
        word("nm_w_11", "백", "백", "Baek", "Hundred (100)", "এক শত (১০০)", "Numbers", MistakeCategory.NUMBERS, "백 원 = 100 KRW."),
        word("nm_w_12", "천", "천", "Cheon", "Thousand (1,000)", "এক হাজার (১,০০০)", "Numbers", MistakeCategory.NUMBERS, "천 원 = 1,000 KRW (~blue banknote)."),
        word("nm_w_13", "만", "만", "Man", "Ten Thousand (10,000)", "দশ হাজার (১০,০০০)", "Numbers", MistakeCategory.NUMBERS, "Korea counts big amounts in units of 10,000 (만)!"),
        word("nm_w_14", "원", "원", "Won", "Korean Won (KRW)", "ওন (কোরিয়ান মুদ্রা)", "Numbers", MistakeCategory.NUMBERS, "Currency unit of South Korea."),
        word("nm_w_15", "시", "시", "Si", "Hour / O'clock", "ঘণ্টা / বাজা", "Numbers", MistakeCategory.NUMBERS, "Uses Native Korean numbers (한 시, 두 시)."),
        word("nm_w_16", "분", "분", "Bun", "Minute", "মিনিট", "Numbers", MistakeCategory.NUMBERS, "Uses Sino-Korean numbers (십 분, 삼십 분)."),
        word("nm_w_17", "층", "층", "Cheung", "Floor (building)", "তলা", "Numbers", MistakeCategory.NUMBERS, "Uses Sino-Korean numbers (일층, 사층)."),
        word("nm_w_18", "번", "번", "Beon", "Number / Times", "নম্বর / বার", "Numbers", MistakeCategory.NUMBERS, "한 번 (once), 2번 출구 (Exit 2)."),
        word("nm_w_19", "개", "개", "Gae", "Item counter", "টি (জিনিস গণনা)", "Numbers", MistakeCategory.NUMBERS, "General counter for objects (사과 두 개)."),
        word("nm_w_20", "명", "명", "Myeong", "People counter", "জন (মানুষ গণনা)", "Numbers", MistakeCategory.NUMBERS, "두 명 = 2 people. Polite equivalent: 분."),
    )

    private val numbersSentences = listOf(
        sentence("phrase_num_1", "만 원이에요", "만 원이야", "Man wo-ni-e-yo", "It is 10,000 KRW", "এটি ১০,০০০ ওন", "Numbers", MistakeCategory.NUMBERS, "1만 = 10,000; 5만 = 50,000."),
        sentence("nm_s_02", "지금 몇 시예요?", "지금 몇 시야?", "Ji-geum myeot si-ye-yo?", "What time is it now?", "এখন কয়টা বাজে?", "Numbers", MistakeCategory.NUMBERS, "Notice Native Korean for hour + Sino-Korean for minutes."),
        sentence("nm_s_03", "지금 세 시 십 분이에요", "지금 세 시 십 분이야", "Ji-geum se si sip bu-ni-e-yo", "It is 3:10 right now", "এখন ৩টা ১০ মিনিট বাজে", "Numbers", MistakeCategory.NUMBERS, "세 (3 Native) + 시, 십 (10 Sino) + 분."),
        sentence("nm_s_04", "오늘 며칠이에요?", "오늘 며칠이야?", "O-neul myeo-chi-ri-e-yo?", "What is today's date?", "আজ কত তারিখ?", "Numbers", MistakeCategory.NUMBERS, "Korean dates follow Year-Month-Day order."),
        sentence("nm_s_05", "두 명이에요", "두 명이야", "Du myeong-i-e-yo", "Table for two people", "আমরা দুই জন", "Numbers", MistakeCategory.NUMBERS, "Hold up 2 fingers when entering busy restaurants."),
        sentence("nm_s_06", "이거 두 개 주세요", "이거 두 개 줘", "I-geo du gae ju-se-yo", "Two of these, please", "দয়া করে এটি দুইটি দিন", "Numbers", MistakeCategory.NUMBERS, "개 works for almost all packaged goods."),
        sentence("nm_s_07", "오천 원이에요", "오천 원이야", "O-cheon wo-ni-e-yo", "It is 5,000 KRW", "এটির দাম ৫,০০০ ওন", "Numbers", MistakeCategory.NUMBERS, "5,000 KRW note is reddish-brown."),
        sentence("nm_s_08", "전화번호가 몇 번이에요?", "전화번호 뭐야?", "Jeon-hwa-beon-ho-ga myeot beo-ni-e-yo?", "What is your phone number?", "আপনার ফোন নম্বর কত?", "Numbers", MistakeCategory.NUMBERS, "Read Korean mobile numbers digit by digit (010 = 공일공)."),
        sentence("nm_s_09", "오 분만 기다려 주세요", "오 분만 기다려 줘", "O bun-man gi-da-ryeo ju-se-yo", "Please wait just 5 minutes", "দয়া করে মাত্র ৫ মিনিট অপেক্ষা করুন", "Numbers", MistakeCategory.NUMBERS, "-만 means 'only / just'."),
        sentence("nm_s_10", "한 시간 걸려요", "한 시간 걸려", "Han si-gan geol-lyeo-yo", "It takes one hour", "এক ঘণ্টা সময় লাগে", "Numbers", MistakeCategory.NUMBERS, "시간 = duration of hours; 시 = clock hour."),
        sentence("nm_s_11", "몇 살이에요?", "몇 살이야?", "Myeot sa-ri-e-yo?", "How old are you?", "আপনার বয়স কত?", "Numbers", MistakeCategory.NUMBERS, "In Korea, age guides whether people use 존댓말 or 반말."),
        sentence("nm_s_12", "스물두 살이에요", "스물두 살이야", "Seu-mul-du sa-ri-e-yo", "I am 22 years old", "আমার বয়স ২২ বছর", "Numbers", MistakeCategory.NUMBERS, "Age uses Native Korean numbers + 살."),
        sentence("nm_s_13", "삼 층으로 올라가세요", "삼 층으로 가", "Sam cheung-eu-ro ol-la-ga-se-yo", "Please go up to the 3rd floor", "দয়া করে ৩য় তলায় উঠুন", "Numbers", MistakeCategory.NUMBERS, "Floors use Sino-Korean (일, 이, 삼...)."),
        sentence("nm_s_14", "첫 번째 버스예요", "첫 번째 버스야", "Cheot beon-jjae beo-seu-ye-yo", "It is the first bus", "এটি প্রথম বাস", "Numbers", MistakeCategory.NUMBERS, "첫 번째 = first, 두 번째 = second."),
        sentence("nm_s_15", "만 원 충전해 주세요", "만 원 충전해 줘", "Man won chung-jeon-hae ju-se-yo", "Please top up 10,000 KRW", "দয়া করে ১০,০০০ ওন রিচার্জ করুন", "Numbers", MistakeCategory.NUMBERS, "Standard T-money recharge phrase at GS25."),
        sentence("nm_s_16", "총 합계가 얼마예요?", "다 해서 얼마야?", "Chong hap-gye-ga eol-ma-ye-yo?", "What is the total altogether?", "সব মিলিয়ে মোট কত হয়েছে?", "Numbers", MistakeCategory.NUMBERS, "Check your bill total politely."),
        sentence("nm_s_17", "반만 주세요", "반만 줘", "Ban-man ju-se-yo", "Please give me only half", "দয়া করে শুধু অর্ধেক দিন", "Numbers", MistakeCategory.NUMBERS, "반 = half."),
        sentence("nm_s_18", "열 시에 만날까요?", "열 시에 만날래?", "Yeol si-e man-nal-kka-yo?", "Shall we meet at 10 o'clock?", "আমরা কি ১০টায় দেখা করব?", "Numbers", MistakeCategory.NUMBERS, "열 = 10 in Native Korean."),
        sentence("nm_s_19", "삼십 퍼센트 할인이에요", "30% 세일이야", "Sam-sip peo-sen-teu ha-ri-ni-e-yo", "It is a 30% discount", "এতে ৩০% ছাড় আছে", "Numbers", MistakeCategory.NUMBERS, "퍼센트 = percent."),
        sentence("nm_s_20", "한 번 더 확인해 주세요", "한 번 더 확인해 줘", "Han beon deo hwa-gin-hae ju-se-yo", "Please double-check one more time", "দয়া করে আরেকবার চেক করুন", "Numbers", MistakeCategory.NUMBERS, "번 counts how many times."),
    )

    val all: List<SurvivalPhrase> =
        immigrationWords + immigrationSentences +
            campusWords + campusSentences +
            emergencyWords + emergencySentences +
            numbersWords + numbersSentences
}
