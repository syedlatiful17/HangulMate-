package com.example.data.seed

import com.example.domain.model.MistakeCategory
import com.example.domain.model.SurvivalPhrase

internal fun word(
    id: String,
    hangul: String,
    casualHangul: String = hangul,
    romanization: String,
    english: String,
    bengali: String,
    category: String,
    mistakeCategory: MistakeCategory = MistakeCategory.SURVIVAL,
    etiquetteNote: String,
) = SurvivalPhrase(
    id = id,
    hangul = hangul,
    casualHangul = casualHangul,
    romanization = romanization,
    english = english,
    bengali = bengali,
    category = category,
    mistakeCategory = mistakeCategory,
    etiquetteNote = etiquetteNote,
    isCustom = false,
    isSentence = false,
)

internal fun sentence(
    id: String,
    hangul: String,
    casualHangul: String,
    romanization: String,
    english: String,
    bengali: String,
    category: String,
    mistakeCategory: MistakeCategory = MistakeCategory.SURVIVAL,
    etiquetteNote: String,
) = SurvivalPhrase(
    id = id,
    hangul = hangul,
    casualHangul = casualHangul,
    romanization = romanization,
    english = english,
    bengali = bengali,
    category = category,
    mistakeCategory = mistakeCategory,
    etiquetteNote = etiquetteNote,
    isCustom = false,
    isSentence = true,
)

object DailyCurriculumBank1 {

    // ==================== GREETINGS: 20 Words + 20 Daily Sentences ====================
    private val greetingsWords = listOf(
        word("gr_w_01", "인사", "인사", "In-sa", "Greeting", "অভিবাদন / সালাম", "Greetings", MistakeCategory.HONORIFICS, "Accompany greetings with a slight nod or 15° bow."),
        word("gr_w_02", "이름", "이름", "I-reum", "Name", "নাম", "Greetings", MistakeCategory.SURVIVAL, "Ask politely using 성함이 어떻게 되세요? for elders."),
        word("gr_w_03", "친구", "친구", "Chin-gu", "Friend (same age)", "বন্ধু", "Greetings", MistakeCategory.HONORIFICS, "In Korea, 친구 usually refers to someone born in the same year."),
        word("gr_w_04", "선배", "선배", "Seon-bae", "Senior (school/work)", "সিনিয়র", "Greetings", MistakeCategory.HONORIFICS, "Address older students respectfully as 선배님."),
        word("gr_w_05", "후배", "후배", "Hu-bae", "Junior", "জুনিয়র", "Greetings", MistakeCategory.HONORIFICS, "Seniors often treat 후배 to coffee or lunch."),
        word("gr_w_06", "가족", "가족", "Ga-jok", "Family", "পরিবার", "Greetings", MistakeCategory.SURVIVAL, "Used frequently when introducing yourself."),
        word("gr_w_07", "아침", "아침", "A-chim", "Morning / Breakfast", "সকাল / সকালের নাস্তা", "Greetings", MistakeCategory.SURVIVAL, "Also used to mean breakfast: 아침 먹었어요?"),
        word("gr_w_08", "오늘", "오늘", "O-neul", "Today", "আজ", "Greetings", MistakeCategory.SURVIVAL, "Essential everyday time word."),
        word("gr_w_09", "내일", "내일", "Nae-il", "Tomorrow", "আগামীকাল", "Greetings", MistakeCategory.SURVIVAL, "Pair with 봐요 for 'See you tomorrow!'."),
        word("gr_w_10", "어제", "어제", "Eo-je", "Yesterday", "গতকাল", "Greetings", MistakeCategory.SURVIVAL, "Used with past tense -았/었어요."),
        word("gr_w_11", "주말", "주말", "Ju-mal", "Weekend", "সপ্তাহান্ত / ছুটির দিন", "Greetings", MistakeCategory.SURVIVAL, "Common Friday small talk: 주말 잘 보내세요."),
        word("gr_w_12", "네", "응", "Ne", "Yes (Polite)", "হ্যাঁ / জি", "Greetings", MistakeCategory.HONORIFICS, "Use 네 with adults/staff; 응 only with close friends."),
        word("gr_w_13", "아니요", "아니", "A-ni-yo", "No (Polite)", "না", "Greetings", MistakeCategory.HONORIFICS, "Say 아니요, 괜찮아요 to politely decline."),
        word("gr_w_14", "잠깐만", "잠깐만", "Jam-kkan-man", "Just a moment", "একটু দাঁড়ান", "Greetings", MistakeCategory.SURVIVAL, "Add -요 (잠깐만요) to make it polite."),
        word("gr_w_15", "괜찮다", "괜찮아", "Gwaen-chan-ta", "To be okay / fine", "ঠিক আছে / সমস্যা নেই", "Greetings", MistakeCategory.HONORIFICS, "Polite form is 괜찮아요."),
        word("gr_w_16", "고향", "고향", "Go-hyang", "Hometown", "নিজ শহর / দেশের বাড়ি", "Greetings", MistakeCategory.SURVIVAL, "Locals often ask 고향이 어디예요?"),
        word("gr_w_17", "나라", "나라", "Na-ra", "Country", "দেশ", "Greetings", MistakeCategory.SURVIVAL, "방글라데시 (Bangladesh) / 한국 (Korea)."),
        word("gr_w_18", "약속", "약속", "Yak-sok", "Promise / Appointment", "প্রতিশ্রুতি / অ্যাপয়েন্টমেন্ট", "Greetings", MistakeCategory.SURVIVAL, "Used for both plans with friends and meetings."),
        word("gr_w_19", "기분", "기분", "Gi-bun", "Mood / Feeling", "মন-মেজাজ / অনুভূতি", "Greetings", MistakeCategory.SURVIVAL, "기분이 좋아요 = I feel good."),
        word("gr_w_20", "행복", "행복", "Haeng-bok", "Happiness", "সুখ / আনন্দ", "Greetings", MistakeCategory.SURVIVAL, "행복하세요 = Be happy!"),
    )

    private val greetingsSentences = listOf(
        sentence("phrase_hon_1", "안녕하세요", "안녕", "An-nyeong-ha-se-yo", "Hello (Formal)", "হ্যালো / নমস্কার (ভদ্রভাবে)", "Greetings", MistakeCategory.HONORIFICS, "Bow slightly (15–30°) when greeting elders or staff."),
        sentence("phrase_hon_2", "감사합니다", "고마워", "Gam-sa-ham-ni-da", "Thank you very much", "অনেক ধন্যবাদ", "Greetings", MistakeCategory.HONORIFICS, "Use 감사합니다 with strangers; 고마워 with friends."),
        sentence("phrase_hon_3", "죄송합니다", "미안해", "Joe-song-ham-ni-da", "I am sorry (Formal)", "দুঃখিত (ভদ্রভাবে)", "Greetings", MistakeCategory.HONORIFICS, "Essential on crowded subways or when bumping into someone."),
        sentence("phrase_hon_4", "실례합니다", "잠깐만", "Sil-lye-ham-ni-da", "Excuse me", "মাফ করবেন / একটু শুনুন", "Greetings", MistakeCategory.HONORIFICS, "Polite opener before asking a stranger a question."),
        sentence("phrase_social_1", "밥 먹었어요?", "밥 먹었어?", "Bap meo-geo-sseo-yo?", "Have you eaten?", "তুমি কি খেয়েছ?", "Greetings", MistakeCategory.HONORIFICS, "Warm Korean greeting similar to asking 'How are you?'."),
        sentence("gr_s_06", "만나서 반갑습니다", "만나서 반가워", "Man-na-seo ban-gap-sseum-ni-da", "Nice to meet you", "আপনার সাথে দেখা হয়ে ভালো লাগল", "Greetings", MistakeCategory.HONORIFICS, "Standard polite phrase on first introductions."),
        sentence("gr_s_07", "제 이름은 아리프예요", "내 이름은 아리프야", "Je i-reum-eun A-ri-peu-ye-yo", "My name is Arif", "আমার নাম আরিফ", "Greetings", MistakeCategory.PARTICLES, "Replace 아리프 with your name when introducing yourself."),
        sentence("gr_s_08", "저는 방글라데시에서 왔어요", "나는 방글라데시에서 왔어", "Jeo-neun Bang-geul-la-de-si-e-seo wa-sseo-yo", "I am from Bangladesh", "আমি বাংলাদেশ থেকে এসেছি", "Greetings", MistakeCategory.PARTICLES, "에서 marks origin ('from')."),
        sentence("gr_s_09", "요즘 어떻게 지내세요?", "요즘 어떻게 지내?", "Yo-jeum eo-tteo-ke ji-nae-se-yo?", "How have you been lately?", "ইদানীং কেমন আছেন?", "Greetings", MistakeCategory.HONORIFICS, "Friendly catch-up question."),
        sentence("gr_s_10", "잘 지냈어요", "잘 지냈어", "Jal ji-nae-sseo-yo", "I have been doing well", "ভালো আছি", "Greetings", MistakeCategory.SURVIVAL, "Standard answer to how you've been."),
        sentence("gr_s_11", "안녕히 가세요", "잘 가", "An-nyeong-hi ga-se-yo", "Goodbye (to person leaving)", "বিদায় (যিনি যাচ্ছেন তাঁকে)", "Greetings", MistakeCategory.HONORIFICS, "Say 가세요 when the other person is leaving."),
        sentence("gr_s_12", "안녕히 계세요", "잘 있어", "An-nyeong-hi gye-se-yo", "Goodbye (to person staying)", "বিদায় (যিনি থাকছেন তাঁকে)", "Greetings", MistakeCategory.HONORIFICS, "Say 계세요 when YOU are leaving a shop or room."),
        sentence("gr_s_13", "수고하세요", "수고해", "Su-go-ha-se-yo", "Thank you for your hard work", "আপনার পরিশ্রমের জন্য ধন্যবাদ", "Greetings", MistakeCategory.HONORIFICS, "Said politely to clerks, drivers, and coworkers when leaving."),
        sentence("gr_s_14", "괜찮습니다", "괜찮아", "Gwaen-chan-sseum-ni-da", "It is okay / No problem", "ঠিক আছে / সমস্যা নেই", "Greetings", MistakeCategory.HONORIFICS, "Polite way to accept an apology or decline an offer."),
        sentence("gr_s_15", "천천히 말씀해 주세요", "천천히 말해 줘", "Cheon-cheon-hi mal-sseum-hae ju-se-yo", "Please speak slowly", "দয়া করে ধীরে বলুন", "Greetings", MistakeCategory.HONORIFICS, "Life-saver when locals speak Korean fast."),
        sentence("gr_s_16", "한국어 조금 할 수 있어요", "한국어 조금 할 수 있어", "Han-gu-geo jo-geum hal su i-sseo-yo", "I can speak a little Korean", "আমি একটু কোরিয়ান বলতে পারি", "Greetings", MistakeCategory.SURVIVAL, "Sets friendly expectations during conversations."),
        sentence("gr_s_17", "다시 한 번 말해 주세요", "다시 말해 줘", "Da-si han beon mal-hae ju-se-yo", "Please say that one more time", "দয়া করে আরেকবার বলুন", "Greetings", MistakeCategory.SURVIVAL, "Polite way to ask someone to repeat."),
        sentence("gr_s_18", "내일 봐요", "내일 봐", "Nae-il bwa-yo", "See you tomorrow", "কাল দেখা হবে", "Greetings", MistakeCategory.SURVIVAL, "Warm parting phrase with classmates."),
        sentence("gr_s_19", "좋은 하루 되세요", "좋은 하루 보내", "Jo-eun ha-ru doe-se-yo", "Have a nice day", "আপনার দিনটি শুভ হোক", "Greetings", MistakeCategory.HONORIFICS, "Polite goodbye to cafe staff and neighbors."),
        sentence("gr_s_20", "주말 잘 보내세요", "주말 잘 보내", "Ju-mal jal bo-nae-se-yo", "Have a great weekend", "সপ্তাহান্ত ভালো কাটুক", "Greetings", MistakeCategory.HONORIFICS, "Used every Friday with colleagues and friends."),
    )

    // ==================== FOOD: 20 Words + 20 Daily Sentences ====================
    private val foodWords = listOf(
        word("phrase_food_1", "식당", "식당", "Sik-dang", "Restaurant", "রেস্তোরাঁ / খাবার দোকান", "Food", MistakeCategory.SURVIVAL, "학생식당 means university cafeteria."),
        word("fd_w_02", "밥", "밥", "Bap", "Cooked rice / Meal", "ভাত / খাবার", "Food", MistakeCategory.SURVIVAL, "Core staple word in Korean meals."),
        word("fd_w_03", "물", "물", "Mul", "Water", "পানি", "Food", MistakeCategory.SURVIVAL, "찬물 = cold water, 따뜻한 물 = warm water."),
        word("fd_w_04", "김치", "김치", "Gim-chi", "Kimchi", "কিমচি", "Food", MistakeCategory.SURVIVAL, "Served free as banchan in almost every Korean meal."),
        word("fd_w_05", "고기", "고기", "Go-gi", "Meat", "মাংস", "Food", MistakeCategory.SURVIVAL, "닭고기 (chicken), 소고기 (beef), 돼지고기 (pork)."),
        word("fd_w_06", "닭고기", "닭고기", "Dak-go-gi", "Chicken meat", "মুরগির মাংস", "Food", MistakeCategory.SURVIVAL, "Great keyword when checking Halal or chicken dishes."),
        word("fd_w_07", "생선", "생선", "Saeng-seon", "Fish (for eating)", "মাছ", "Food", MistakeCategory.SURVIVAL, "생선구이 = grilled fish."),
        word("fd_w_08", "야채", "야채", "Ya-chae", "Vegetables", "শাকসবজি", "Food", MistakeCategory.SURVIVAL, "Useful for vegetarian orders."),
        word("fd_w_09", "과일", "과일", "Gwa-il", "Fruit", "ফলমূল", "Food", MistakeCategory.SURVIVAL, "Common dessert or market item."),
        word("fd_w_10", "커피", "커피", "Keo-pi", "Coffee", "কফি", "Food", MistakeCategory.SURVIVAL, "아이스 아메리카노 is Korea's favorite drink."),
        word("fd_w_11", "차", "차", "Cha", "Tea", "চা", "Food", MistakeCategory.SURVIVAL, "녹차 = green tea, 홍차 = black tea."),
        word("fd_w_12", "메뉴", "메뉴", "Me-nyu", "Menu", "মেনু", "Food", MistakeCategory.SURVIVAL, "Ask 메뉴판 주세요 for a menu board."),
        word("fd_w_13", "반찬", "반찬", "Ban-chan", "Side dishes", "সাইড ডিশ", "Food", MistakeCategory.SURVIVAL, "Free refills are standard in Korea!"),
        word("fd_w_14", "국", "국", "Guk", "Soup", "স্যুপ / ঝোল", "Food", MistakeCategory.SURVIVAL, "미역국 = seaweed soup."),
        word("fd_w_15", "빵", "빵", "Ppang", "Bread / Bakery item", "পাউরুটি / ব্রেড", "Food", MistakeCategory.SURVIVAL, "빵집 = bakery."),
        word("fd_w_16", "우유", "우유", "U-yu", "Milk", "দুধ", "Food", MistakeCategory.SURVIVAL, "바나나 우유 is a famous convenience store drink."),
        word("fd_w_17", "달걀", "달걀", "Dal-gyal", "Egg", "ডিম", "Food", MistakeCategory.SURVIVAL, "Also called 계란 (gye-ran)."),
        word("fd_w_18", "젓가락", "젓가락", "Jeot-ga-rak", "Chopsticks", "চপস্টিকস", "Food", MistakeCategory.SURVIVAL, "Never stick chopsticks upright in rice."),
        word("fd_w_19", "숟가락", "숟가락", "Sut-ga-rak", "Spoon", "চামচ", "Food", MistakeCategory.SURVIVAL, "Check the side drawer of restaurant tables for utensils."),
        word("fd_w_20", "디저트", "디저트", "Di-jeo-teu", "Dessert", "ডেজার্ট / মিষ্টি খাবার", "Food", MistakeCategory.SURVIVAL, "빙수 (shaved ice) is a popular Korean dessert."),
    )

    private val foodSentences = listOf(
        sentence("phrase_gs25_2", "떡볶이 하나 주세요", "떡볶이 하나 줘", "Tteok-bok-ki ha-na ju-se-yo", "One Tteokbokki, please", "একটি তকবোক্কি দিন, অনুগ্রহ করে", "Food", MistakeCategory.SURVIVAL, "Adding 주세요 softens any request into polite Korean."),
        sentence("phrase_food_2", "안 맵게 해 주세요", "안 맵게 해 줘", "An maep-ge hae ju-se-yo", "Please make it not spicy", "অনুগ্রহ করে ঝাল কম দেবেন", "Food", MistakeCategory.PARTICLES, "Super helpful if you prefer mild dishes."),
        sentence("phrase_food_3", "물 좀 주세요", "물 좀 줘", "Mul jom ju-se-yo", "Please give me some water", "দয়া করে একটু পানি দিন", "Food", MistakeCategory.SURVIVAL, "Many places have self-serve water dispensers (물 셀프)."),
        sentence("phrase_food_4", "맛있게 드세요", "맛있게 먹어", "Ma-sit-ge deu-se-yo", "Enjoy your meal", "খাবার উপভোগ করুন", "Food", MistakeCategory.HONORIFICS, "Polite phrase said to diners."),
        sentence("phrase_food_5", "계산해 주세요", "계산할게", "Gye-san-hae ju-se-yo", "Please check / I'd like to pay", "দয়া করে বিলটি নিন", "Food", MistakeCategory.SURVIVAL, "In Korea you usually pay at the front counter."),
        sentence("phrase_food_6", "돼지고기 빼 주세요", "돼지고기 빼 줘", "Dwae-ji-go-gi ppae ju-se-yo", "Please leave out pork", "অনুগ্রহ করে শুয়োরের মাংস বাদ দিন", "Food", MistakeCategory.SURVIVAL, "Essential dietary phrase for Halal / vegetarian eaters."),
        sentence("fd_s_07", "여기요, 주문할게요", "여기요, 주문할게", "Yeo-gi-yo, ju-mun-hal-ge-yo", "Excuse me, I'd like to order", "শুনুন, আমি অর্ডার করব", "Food", MistakeCategory.SURVIVAL, "Call servers politely with 여기요!"),
        sentence("fd_s_08", "메뉴판 좀 주세요", "메뉴판 줘", "Me-nyu-pan jom ju-se-yo", "Please give me the menu", "দয়া করে মেনুটা দিন", "Food", MistakeCategory.SURVIVAL, "Standard opening request when seated."),
        sentence("fd_s_09", "추천 메뉴가 뭐예요?", "추천 메뉴 뭐야?", "Chu-cheon me-nyu-ga mwo-ye-yo?", "What is your recommended dish?", "আপনাদের সেরা খাবার কোনটি?", "Food", MistakeCategory.PARTICLES, "Great way to discover house specialties."),
        sentence("fd_s_10", "잘 먹겠습니다", "잘 먹을게", "Jal meok-ge-sseum-ni-da", "Thank you for the meal (before eating)", "আনন্দের সাথে খাচ্ছি (খাওয়ার আগে)", "Food", MistakeCategory.HONORIFICS, "Always say before eating when someone cooks or pays."),
        sentence("fd_s_11", "잘 먹었습니다", "잘 먹었어", "Jal meo-geo-sseum-ni-da", "Thank you for the meal (after eating)", "খাবার খুব ভালো ছিল (খাওয়ার পরে)", "Food", MistakeCategory.HONORIFICS, "Say to the chef/cashier when leaving."),
        sentence("fd_s_12", "정말 맛있어요!", "진짜 맛있어!", "Jeong-mal ma-si-sseo-yo!", "It is really delicious!", "এটা সত্যিই খুব সুস্বাদু!", "Food", MistakeCategory.SURVIVAL, "Complimenting the food brings warm smiles."),
        sentence("fd_s_13", "포장 되나요?", "포장 돼?", "Po-jang doe-na-yo?", "Is takeout available?", "পার্সেল / টেকআউট নেওয়া যাবে?", "Food", MistakeCategory.SURVIVAL, "포장 = to-go / wrapped."),
        sentence("fd_s_14", "여기서 먹고 갈게요", "여기서 먹을게", "Yeo-gi-seo meok-go gal-ge-yo", "I will eat here (dine-in)", "আমি এখানেই বসে খাব", "Food", MistakeCategory.PARTICLES, "Cafes ask 매장 (dine-in) vs 포장 (takeout) because of cup rules."),
        sentence("fd_s_15", "반찬 더 주세요", "반찬 더 줘", "Ban-chan deo ju-se-yo", "Please give more side dishes", "দয়া করে আরও সাইড ডিশ দিন", "Food", MistakeCategory.SURVIVAL, "Refilling side dishes is free in Korea."),
        sentence("fd_s_16", "고기는 안 먹어요", "고기는 안 먹어", "Go-gi-neun an meo-geo-yo", "I do not eat meat", "আমি মাংস খাই না", "Food", MistakeCategory.PARTICLES, "Useful for vegetarian meals."),
        sentence("fd_s_17", "아이스 아메리카노 한 잔 주세요", "아아 한 잔 줘", "A-i-seu a-me-ri-ka-no han jan ju-se-yo", "One iced Americano, please", "এক কাপ আইসড আমেরিকানো দিন", "Food", MistakeCategory.NUMBERS, "잔 is the counter for cups/glasses."),
        sentence("fd_s_18", "영수증 주세요", "영수증 줘", "Yeong-su-jeung ju-se-yo", "Please give me the receipt", "দয়া করে রসিদটি দিন", "Food", MistakeCategory.SURVIVAL, "Helpful when splitting expenses or tracking budgets."),
        sentence("fd_s_19", "화장실이 어디예요?", "화장실 어디야?", "Hwa-jang-si-ri eo-di-ye-yo?", "Where is the restroom?", "ওয়াশরুম কোথায়?", "Food", MistakeCategory.PARTICLES, "Ask for the restroom door passcode (비밀번호) in small cafes."),
        sentence("fd_s_20", "배불러요", "배불러", "Bae-bul-leo-yo", "I am full", "আমার পেট ভরে গেছে", "Food", MistakeCategory.SURVIVAL, "Polite way to stop friends from ordering too much."),
    )

    // ==================== SHOPPING: 20 Words + 20 Daily Sentences ====================
    private val shoppingWords = listOf(
        word("sh_w_01", "편의점", "편의점", "Pyeo-nui-jeom", "Convenience store (GS25/CU)", "সুপারশপ / কনভিনিয়েন্স স্টোর", "Shopping", MistakeCategory.SURVIVAL, "Open 24/7 across South Korea."),
        word("sh_w_02", "마트", "마트", "Ma-teu", "Supermarket / Mart", "সুপারমার্কেট", "Shopping", MistakeCategory.SURVIVAL, "Emart, Lotte Mart, Homeplus."),
        word("sh_w_03", "가격", "가격", "Ga-gyeok", "Price", "দাম / মূল্য", "Shopping", MistakeCategory.NUMBERS, "가격표 = price tag."),
        word("sh_w_04", "할인", "할인", "Ha-rin", "Discount", "ছাড় / ডিসকাউন্ট", "Shopping", MistakeCategory.NUMBERS, "Look for 1+1 or 2+1 signs in GS25."),
        word("sh_w_05", "현금", "현금", "Hyeon-geum", "Cash", "নগদ টাকা", "Shopping", MistakeCategory.NUMBERS, "Needed for T-money top-ups and street stalls."),
        word("sh_w_06", "카드", "카드", "Ka-deu", "Card (Debit/Credit)", "কার্ড", "Shopping", MistakeCategory.SURVIVAL, "Accepted virtually everywhere in Korea."),
        word("sh_w_07", "영수증", "영수증", "Yeong-su-jeung", "Receipt", "রসিদ / বিল", "Shopping", MistakeCategory.SURVIVAL, "Keep receipts if you may exchange items."),
        word("sh_w_08", "봉투", "봉투", "Bong-tu", "Plastic / Shopping bag", "ব্যাগ / পলিথিন", "Shopping", MistakeCategory.SURVIVAL, "Costs ~100 KRW due to eco laws."),
        word("sh_w_09", "옷", "옷", "Ot", "Clothes", "কাপড় / পোশাক", "Shopping", MistakeCategory.SURVIVAL, "옷가게 = clothing store."),
        word("sh_w_10", "신발", "신발", "Sin-bal", "Shoes", "জুতা", "Shopping", MistakeCategory.SURVIVAL, "Korean shoe sizes use millimeters (e.g., 260mm)."),
        word("sh_w_11", "사이즈", "사이즈", "Sa-i-jeu", "Size", "সাইজ / মাপ", "Shopping", MistakeCategory.SURVIVAL, "Ask for larger/smaller size in stores."),
        word("sh_w_12", "색깔", "색깔", "Saek-kkal", "Color", "রং", "Shopping", MistakeCategory.SURVIVAL, "다른 색깔 = another color."),
        word("sh_w_13", "교환", "교환", "Gyo-hwan", "Exchange", "বদল / এক্সচেঞ্জ", "Shopping", MistakeCategory.SURVIVAL, "Usually allowed within 7 days with receipt."),
        word("sh_w_14", "환불", "환불", "Hwan-bul", "Refund", "রিফান্ড / টাকা ফেরত", "Shopping", MistakeCategory.SURVIVAL, "Keep tags attached for refunds."),
        word("sh_w_15", "선물", "선물", "Seon-mul", "Gift / Present", "উপহার", "Shopping", MistakeCategory.SURVIVAL, "Ask for 선물 포장 (gift wrapping)."),
        word("sh_w_16", "가방", "가방", "Ga-bang", "Backpack / Bag", "ব্যাগ", "Shopping", MistakeCategory.SURVIVAL, "Bring an eco-bag (에코백) when grocery shopping."),
        word("sh_w_17", "우산", "우산", "U-san", "Umbrella", "ছাতা", "Shopping", MistakeCategory.SURVIVAL, "Sold inside GS25/CU whenever it rains."),
        word("sh_w_18", "지갑", "지갑", "Ji-gap", "Wallet", "মানিব্যাগ", "Shopping", MistakeCategory.SURVIVAL, "Keep your ARC and transit card safely inside."),
        word("sh_w_19", "택배", "택배", "Taek-bae", "Parcel delivery", "পার্সেল ডেলিভারি", "Shopping", MistakeCategory.SURVIVAL, "Coupang & GS25 parcel lockers use 택배."),
        word("sh_w_20", "계산대", "계산대", "Gye-san-dae", "Checkout counter", "ক্যাশ কাউন্টার", "Shopping", MistakeCategory.SURVIVAL, "Line up at 계산대 to pay."),
    )

    private val shoppingSentences = listOf(
        sentence("phrase_gs25_1", "이거 얼마예요?", "이거 얼마야?", "I-geo eol-ma-ye-yo?", "How much is this?", "এটার দাম কত?", "Shopping", MistakeCategory.NUMBERS, "Point politely with an open hand."),
        sentence("phrase_gs25_3", "봉투 필요해요", "봉투 줘", "Bong-tu pi-ryo-hae-yo", "I need a shopping bag", "আমার একটি ব্যাগ লাগবে", "Shopping", MistakeCategory.SURVIVAL, "Cashiers charge ~100 KRW for a bag."),
        sentence("phrase_gs25_4", "전자레인지에 데워 주세요", "이거 데워 줘", "Jeon-ja-re-in-ji-e de-wo ju-se-yo", "Please heat this in the microwave", "দয়া করে এটি মাইক্রোওয়েভে গরম করে দিন", "Shopping", MistakeCategory.PARTICLES, "Particle 에 marks location."),
        sentence("phrase_gs25_5", "영수증 버려 주세요", "영수증 버려 줘", "Yeong-su-jeung beo-ryeo ju-se-yo", "Please discard the receipt", "রসিদটি ফেলে দিন, ধন্যবাদ", "Shopping", MistakeCategory.SURVIVAL, "Common reply to 영수증 드릴까요?"),
        sentence("phrase_num_2", "카드로 결제할게요", "카드로 낼게", "Ka-deu-ro gyeol-je-hal-ge-yo", "I will pay by card", "আমি কার্ড দিয়ে পেমেন্ট করব", "Shopping", MistakeCategory.PARTICLES, "Particle -(으)로 means 'by means of'."),
        sentence("sh_s_06", "네, 데워 주세요", "응, 데워 줘", "Ne, de-wo ju-se-yo", "Yes, please heat it up", "হ্যাঁ, গরম করে দিন", "Shopping", MistakeCategory.SURVIVAL, "Used when GS25 staff asks 데워 드릴까요?"),
        sentence("sh_s_07", "봉투는 괜찮아요", "봉투는 됐어", "Bong-tu-neun gwaen-cha-na-yo", "I don't need a bag, thank you", "ব্যাগ লাগবে না, ঠিক আছে", "Shopping", MistakeCategory.SURVIVAL, "Polite way to decline a paid plastic bag."),
        sentence("sh_s_08", "현금으로 낼게요", "현금으로 낼게", "Hyeon-geu-meu-ro nael-ge-yo", "I will pay with cash", "আমি নগদ টাকা দেব", "Shopping", MistakeCategory.PARTICLES, "Use 현금 at traditional markets or street food stalls."),
        sentence("sh_s_09", "조금 깎아 주세요", "좀 깎아 줘", "Jo-geum kka-kka ju-se-yo", "Please give me a small discount", "দয়া করে দাম একটু কমান", "Shopping", MistakeCategory.NUMBERS, "Appropriate at traditional markets (전통시장), not department stores."),
        sentence("sh_s_10", "입어 봐도 돼요?", "입어 봐도 돼?", "I-beo bwa-do dwae-yo?", "May I try this on?", "আমি কি এটা পরে দেখতে পারি?", "Shopping", MistakeCategory.SURVIVAL, "Use 탈의실 (fitting room) after asking."),
        sentence("sh_s_11", "더 큰 사이즈 있어요?", "더 큰 거 있어?", "Deo keun sa-i-jeu i-sseo-yo?", "Do you have a larger size?", "এর চেয়ে বড় সাইজ আছে কি?", "Shopping", MistakeCategory.SURVIVAL, "Swap 큰 (big) with 작은 (small) as needed."),
        sentence("sh_s_12", "다른 색깔 있어요?", "다른 색 있어?", "Da-reun saek-kkal i-sseo-yo?", "Do you have another color?", "অন্য রঙের আছে কি?", "Shopping", MistakeCategory.SURVIVAL, "Useful in clothing and shoe shops."),
        sentence("sh_s_13", "이거 새 걸로 주세요", "새 걸로 줘", "I-geo sae geol-lo ju-se-yo", "Please give me a brand-new one", "দয়া করে নতুন একটা দিন", "Shopping", MistakeCategory.SURVIVAL, "Often used for boxed electronics or cosmetics."),
        sentence("sh_s_14", "교환하고 싶어요", "바꾸고 싶어", "Gyo-hwan-ha-go si-peo-yo", "I would like to exchange this", "আমি এটা বদলাতে চাই", "Shopping", MistakeCategory.SURVIVAL, "Bring your receipt and original packaging."),
        sentence("sh_s_15", "환불할 수 있어요?", "환불 돼?", "Hwan-bul-hal su i-sseo-yo?", "Can I get a refund?", "টাকা ফেরত পাওয়া যাবে কি?", "Shopping", MistakeCategory.SURVIVAL, "Ask politely with receipt in hand."),
        sentence("sh_s_16", "선물 포장해 주세요", "선물 포장해 줘", "Seon-mul po-jang-hae ju-se-yo", "Please gift-wrap this", "দয়া করে গিফট র‍্যাপ করে দিন", "Shopping", MistakeCategory.SURVIVAL, "Most department stores wrap gifts free."),
        sentence("sh_s_17", "할인 중이에요?", "세일 중이야?", "Ha-rin jung-i-e-yo?", "Is this on sale?", "এটার ওপর কি ডিসকাউন্ট চলছে?", "Shopping", MistakeCategory.SURVIVAL, "Check promo end dates at convenience stores."),
        sentence("sh_s_18", "원플러스원(1+1)이에요?", "원플원이야?", "Won-peul-leo-seu-wo-ni-e-yo?", "Is this buy-one-get-one-free?", "এটা কি ১+১ অফার?", "Shopping", MistakeCategory.NUMBERS, "In Korea, BOGO is called 원플러스원."),
        sentence("sh_s_19", "신용카드 돼요?", "카드 돼?", "Sin-yong-ka-deu dwae-yo?", "Do you accept credit cards?", "ক্রেডিট কার্ড নেওয়া হয়?", "Shopping", MistakeCategory.SURVIVAL, "Helpful before ordering at small booths."),
        sentence("sh_s_20", "그냥 구경하고 있어요", "그냥 보고 있어", "Geu-nyang gu-gyeong-ha-go i-sseo-yo", "I am just looking around", "আমি শুধু ঘুরে দেখছি", "Shopping", MistakeCategory.SURVIVAL, "Polite reply when shopkeepers ask what you need."),
    )

    // ==================== TRANSIT: 20 Words + 20 Daily Sentences ====================
    private val transitWords = listOf(
        word("tr_w_01", "지하철", "지하철", "Ji-ha-cheol", "Subway / Metro", "সাবওয়ে / মেট্রো রেল", "Transit", MistakeCategory.SURVIVAL, "Seoul Metro has colored numbered lines 1–9."),
        word("tr_w_02", "버스", "버스", "Beo-seu", "Bus", "বাস", "Transit", MistakeCategory.SURVIVAL, "Tap T-money when boarding AND getting off."),
        word("tr_w_03", "택시", "택시", "Taek-si", "Taxi", "ট্যাক্সি", "Transit", MistakeCategory.SURVIVAL, "Kakao T app lets you call taxis easily."),
        word("tr_w_04", "기차", "기차", "Gi-cha", "Train (KTX/ITX)", "ট্রেন", "Transit", MistakeCategory.SURVIVAL, "KTX connects Seoul to Busan in ~2.5 hours."),
        word("tr_w_05", "비행기", "비행기", "Bi-haeng-gi", "Airplane", "উড়োজাহাজ", "Transit", MistakeCategory.SURVIVAL, "인천공항 = Incheon International Airport."),
        word("tr_w_06", "공항", "공항", "Gong-hang", "Airport", "বিমানবন্দর", "Transit", MistakeCategory.SURVIVAL, "공항버스 = airport limousine bus."),
        word("tr_w_07", "역", "역", "Yeok", "Station", "স্টেশন", "Transit", MistakeCategory.SURVIVAL, "서울역 = Seoul Station."),
        word("tr_w_08", "정류장", "정류장", "Jeong-nyu-jang", "Bus stop", "বাস স্টপ", "Transit", MistakeCategory.SURVIVAL, "Displays show exact bus arrival minutes."),
        word("tr_w_09", "출구", "출구", "Chul-gu", "Exit", "বাইরে যাওয়ার পথ / এক্সিট", "Transit", MistakeCategory.NUMBERS, "Always check exit numbers on Naver Map."),
        word("tr_w_10", "입구", "입구", "Ip-gu", "Entrance", "প্রবেশ পথ", "Transit", MistakeCategory.SURVIVAL, "Opposite of 출구."),
        word("tr_w_11", "환승", "환승", "Hwan-seung", "Transfer (bus/subway)", "লাইন/বাস পরিবর্তন (ট্রান্সফার)", "Transit", MistakeCategory.SURVIVAL, "Free transfers within 30 minutes with T-money!"),
        word("tr_w_12", "표", "표", "Pyo", "Ticket", "টিকিট", "Transit", MistakeCategory.SURVIVAL, "일회용 교통카드 = single-journey subway card."),
        word("tr_w_13", "지도", "지도", "Ji-do", "Map", "মানচিত্র / ম্যাপ", "Transit", MistakeCategory.SURVIVAL, "Naver Map & KakaoMap work best in Korea."),
        word("tr_w_14", "오른쪽", "오른쪽", "O-reun-jjok", "Right side", "ডান দিক", "Transit", MistakeCategory.SURVIVAL, "오른쪽으로 가세요 = Go right."),
        word("tr_w_15", "왼쪽", "왼쪽", "Oen-jjok", "Left side", "বাম দিক", "Transit", MistakeCategory.SURVIVAL, "왼쪽으로 가세요 = Go left."),
        word("tr_w_16", "직진", "직진", "Jik-jin", "Straight ahead", "সোজা সামনে", "Transit", MistakeCategory.SURVIVAL, "Often used when directing taxi drivers."),
        word("tr_w_17", "티머니", "티머니", "Ti-meo-ni", "T-money transit card", "টি-মানি কার্ড", "Transit", MistakeCategory.SURVIVAL, "Works in subways, buses, taxis, and GS25."),
        word("tr_w_18", "충전", "충전", "Chung-jeon", "Top-up / Recharge", "রিচার্জ", "Transit", MistakeCategory.SURVIVAL, "Also means phone battery charging (핸드폰 충전)."),
        word("tr_w_19", "노약자석", "노약자석", "No-yak-ja-seok", "Priority seating", "সংরক্ষিত আসন (বয়স্ক/গর্ভবতী)", "Transit", MistakeCategory.HONORIFICS, "Keep these end-car seats free for elders & pregnant riders."),
        word("tr_w_20", "막차", "막차", "Mak-cha", "Last train / bus of night", "রাতের শেষ ট্রেন/বাস", "Transit", MistakeCategory.SURVIVAL, "Most Seoul subways stop around midnight."),
    )

    private val transitSentences = listOf(
        sentence("phrase_transit_1", "티머니 충전해 주세요", "티머니 충전해 줘", "Ti-meo-ni chung-jeon-hae ju-se-yo", "Please top up my T-money card", "আমার টি-মানি কার্ড রিচার্জ করে দিন", "Transit", MistakeCategory.SURVIVAL, "T-money top-ups at stores require cash."),
        sentence("phrase_transit_2", "지하철역이 어디예요?", "지하철역 어디야?", "Ji-ha-cheol-lyeo-gi eo-di-ye-yo?", "Where is the subway station?", "সাবওয়ে স্টেশন কোথায়?", "Transit", MistakeCategory.PARTICLES, "Subject particle 이 follows consonant 역."),
        sentence("phrase_transit_3", "네, 여기서 내려요", "응, 여기서 내려", "Ne, yeo-gi-seo nae-ryeo-yo", "Yes, I am getting off here", "হ্যাঁ, আমি এখানে নামছি", "Transit", MistakeCategory.PARTICLES, "Use 에서 for action location."),
        sentence("phrase_transit_4", "몇 번 출구예요?", "몇 번 출구야?", "Myeot beon chul-gu-ye-yo?", "Which exit number is it?", "এটি কত নম্বর এক্সিট?", "Transit", MistakeCategory.NUMBERS, "Stations use numbered exits (1번 출구)."),
        sentence("tr_s_05", "이 버스 시청 가요?", "이 버스 시청 가?", "I beo-seu Si-cheong ga-yo?", "Does this bus go to City Hall?", "এই বাস কি সিটি হলের দিকে যায়?", "Transit", MistakeCategory.SURVIVAL, "Quick check with the driver when boarding."),
        sentence("tr_s_06", "어디에서 갈아타요?", "어디서 갈아타?", "Eo-di-e-seo ga-ra-ta-yo?", "Where do I transfer?", "কোথায় ট্রান্সফার (বদল) করতে হবে?", "Transit", MistakeCategory.PARTICLES, "갈아타다 = 환승하다 (to transfer)."),
        sentence("tr_s_07", "서울역까지 얼마나 걸려요?", "서울역까지 얼마나 걸려?", "Seo-ul-lyeok-kka-ji eol-ma-na geol-lyeo-yo?", "How long does it take to Seoul Station?", "সিউল স্টেশন যেতে কত সময় লাগে?", "Transit", MistakeCategory.PARTICLES, "-까지 means 'until / to [destination]'."),
        sentence("tr_s_08", "여기에 세워 주세요", "여기 세워 줘", "Yeo-gi-e se-wo ju-se-yo", "Please stop here (in a taxi)", "দয়া করে এখানে গাড়ি থামান", "Transit", MistakeCategory.SURVIVAL, "Tell the taxi driver when you reach your door."),
        sentence("tr_s_09", "오른쪽으로 가 주세요", "오른쪽으로 가 줘", "O-reun-jjo-geu-ro ga ju-se-yo", "Please go to the right", "দয়া করে ডান দিকে যান", "Transit", MistakeCategory.PARTICLES, "Use -(으)로 for direction."),
        sentence("tr_s_10", "왼쪽으로 돌아 주세요", "왼쪽으로 돌아 줘", "Oen-jjo-geu-ro do-ra ju-se-yo", "Please turn left", "দয়া করে বাম দিকে ঘুরুন", "Transit", MistakeCategory.PARTICLES, "돌다 = to turn."),
        sentence("tr_s_11", "직진해 주세요", "직진해 줘", "Jik-jin-hae ju-se-yo", "Please go straight", "দয়া করে সোজা যান", "Transit", MistakeCategory.SURVIVAL, "Helpful when guiding delivery or taxi drivers."),
        sentence("tr_s_12", "길 좀 물어볼게요", "길 좀 물어볼게", "Gil jom mu-reo-bol-ge-yo", "May I ask for directions?", "একটু রাস্তা সম্পর্কে জিজ্ঞাসা করব", "Transit", MistakeCategory.SURVIVAL, "Polite opener on the street."),
        sentence("tr_s_13", "잠시만요, 지나갈게요", "잠깐만, 지나갈게", "Jam-si-man-yo, ji-na-gal-ge-yo", "Excuse me, coming through", "একটু জায়গা দেবেন, আমি পার হব", "Transit", MistakeCategory.HONORIFICS, "Essential in packed Seoul subway cars."),
        sentence("tr_s_14", "공항 가는 버스가 어디예요?", "공항 버스 어디 있어?", "Gong-hang ga-neun beo-seu-ga eo-di-ye-yo?", "Where is the bus to the airport?", "বিমানবন্দরে যাওয়ার বাস কোথায়?", "Transit", MistakeCategory.SURVIVAL, "Look for 리무진 버스 signs."),
        sentence("tr_s_15", "이 주소로 가 주세요", "이 주소로 가 줘", "I ju-so-ro ga ju-se-yo", "Please go to this address", "দয়া করে এই ঠিকানায় চলুন", "Transit", MistakeCategory.PARTICLES, "Show your phone address to the taxi driver."),
        sentence("tr_s_16", "트렁크 좀 열어 주세요", "트렁크 열어 줘", "Teu-reong-keu jom yeo-reo ju-se-yo", "Please open the trunk", "দয়া করে ডিকি (ট্রাঙ্ক) খুলে দিন", "Transit", MistakeCategory.SURVIVAL, "Needed when carrying suitcases in a taxi."),
        sentence("tr_s_17", "여기가 무슨 역이에요?", "여기 무슨 역이야?", "Yeo-gi-ga mu-seun yeo-gi-e-yo?", "What station is this?", "এটি কোন স্টেশন?", "Transit", MistakeCategory.PARTICLES, "Great check if you missed the announcement."),
        sentence("tr_s_18", "다음 역에서 내려야 해요", "다음 역에서 내려야 해", "Da-eum yeo-ge-seo nae-ryeo-ya hae-yo", "I have to get off at the next station", "আমাকে পরের স্টেশনে নামতে হবে", "Transit", MistakeCategory.PARTICLES, "Move toward the doors smoothly before stopping."),
        sentence("tr_s_19", "걸어서 몇 분 걸려요?", "걸어서 몇 분 걸려?", "Geo-reo-seo myeot bun geol-lyeo-yo?", "How many minutes does it take on foot?", "হেঁটে যেতে কত মিনিট লাগে?", "Transit", MistakeCategory.NUMBERS, "분 = minutes."),
        sentence("tr_s_20", "막차가 몇 시예요?", "막차 몇 시야?", "Mak-cha myeot si-ye-yo?", "What time is the last train/bus?", "শেষ ট্রেন/বাস কয়টায়?", "Transit", MistakeCategory.NUMBERS, "Always check before staying out late."),
    )

    val all: List<SurvivalPhrase> =
        greetingsWords + greetingsSentences +
            foodWords + foodSentences +
            shoppingWords + shoppingSentences +
            transitWords + transitSentences
}
