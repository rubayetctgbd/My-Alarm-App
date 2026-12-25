package com.example.data

/**
 * Categories 7–13 (every single requested Bengali task preserved verbatim)
 * plus unified CategoryCatalog accessor and search helper.
 */
object CategoryCatalogPart2 {
    private fun task(
        id: String,
        bn: String,
        en: String,
        isFinancial: Boolean = false,
        isMedical: Boolean = false,
        isCustom: Boolean = false,
    ) = TaskTemplate(id, bn, en, isFinancial = isFinancial, isMedical = isMedical, isCustom = isCustom)

    val categories: List<CategoryDef> = listOf(
        // CATEGORY 7: নির্দিষ্ট তারিখের কাজ (Date-Based Tasks)
        CategoryDef(
            id = "date_based",
            nameBn = "নির্দিষ্ট তারিখের কাজ",
            nameEn = "Date-Based Tasks",
            iconKey = "event",
            defaultRepeat = RepeatType.ONCE,
            subcategories = listOf(
                SubcategoryDef(
                    id = "date_all",
                    nameBn = "নির্ধারিত তারিখের অ্যাপয়েন্টমেন্ট ও কাজ",
                    nameEn = "Scheduled Dates & Appointments",
                    tasks = listOf(
                        task("dt_1", "কাউকে টাকা ফেরত দেওয়া", "Return money to someone", isFinancial = true),
                        task("dt_2", "কারও কাছ থেকে টাকা নেওয়া", "Collect money from someone", isFinancial = true),
                        task("dt_3", "বন্ধুর সঙ্গে দেখা করা", "Meet a friend"),
                        task("dt_4", "ডাক্তারের অ্যাপয়েন্টমেন্ট", "Doctor's appointment", isMedical = true),
                        task("dt_5", "সন্তানের ডাক্তারের অ্যাপয়েন্টমেন্ট", "Child's doctor appointment", isMedical = true),
                        task("dt_6", "পরীক্ষার তারিখ", "Exam date"),
                        task("dt_7", "পরীক্ষার ফরম পূরণ", "Fill exam form"),
                        task("dt_8", "চাকরির আবেদন জমা দেওয়া", "Submit job application"),
                        task("dt_9", "চাকরির ইন্টারভিউ", "Job interview"),
                        task("dt_10", "অফিসের রিপোর্ট জমা দেওয়া", "Submit office report"),
                        task("dt_11", "প্রজেক্ট জমা দেওয়া", "Submit project"),
                        task("dt_12", "কাস্টমারের কাছে পণ্য পাঠানো", "Ship order to customer"),
                        task("dt_13", "কাস্টমারের কাছ থেকে টাকা সংগ্রহ", "Collect payment from customer", isFinancial = true),
                        task("dt_14", "অনলাইন অর্ডার ডেলিভারি", "Online order delivery"),
                        task("dt_15", "পার্সেল সংগ্রহ করা", "Pick up parcel"),
                        task("dt_16", "কুরিয়ার অফিস থেকে পণ্য নেওয়া", "Collect item from courier office"),
                        task("dt_17", "বাস বা ট্রেনের টিকিট কাটার সময়", "Buy bus or train ticket"),
                        task("dt_18", "বিমানের টিকিটের তারিখ", "Flight ticket date"),
                        task("dt_19", "ভ্রমণের প্রস্তুতি", "Travel preparation"),
                        task("dt_20", "হোটেল বুকিংয়ের তারিখ", "Hotel booking date"),
                        task("dt_21", "মিটিংয়ের সময়", "Meeting time"),
                        task("dt_22", "জমি বা ফ্ল্যাটের কাগজপত্রের কাজ", "Land or flat paperwork"),
                        task("dt_23", "জমির দলিল সংগ্রহ", "Collect land deed"),
                        task("dt_24", "চুক্তির মেয়াদ শেষ হওয়া", "Contract expiry date"),
                        task("dt_25", "ভাড়ার চুক্তি নবায়ন", "Renew rental agreement"),
                        task("dt_26", "ব্যাংকের নির্দিষ্ট কাজ", "Specific bank task", isFinancial = true),
                        task("dt_27", "ব্যাংক অ্যাকাউন্টের কাগজপত্র জমা", "Submit bank account documents", isFinancial = true),
                        task("dt_28", "ভিসার আবেদন", "Visa application"),
                        task("dt_29", "ভিসা ইন্টারভিউ", "Visa interview"),
                        task("dt_30", "পাসপোর্ট সংগ্রহ", "Collect passport"),
                        task("dt_31", "কোনো প্রয়োজনীয় সভায় উপস্থিত থাকা", "Attend an important meeting"),
                        task("dt_32", "গুরুত্বপূর্ণ কাগজ সংগ্রহ করা", "Collect important documents"),
                        task("dt_33", "অনলাইনে কোনো পেমেন্টের শেষ তারিখ", "Online payment deadline", isFinancial = true),
                        task("dt_34", "সরকারি ফরম জমা দেওয়ার শেষ তারিখ", "Government form deadline"),
                    ),
                ),
            ),
        ),

        // CATEGORY 8: ব্যবসা ও অফিস (Business & Office Tasks)
        CategoryDef(
            id = "business",
            nameBn = "ব্যবসা ও অফিস",
            nameEn = "Business & Office",
            iconKey = "storefront",
            defaultRepeat = RepeatType.DAILY,
            isFinancialCategory = true,
            subcategories = listOf(
                SubcategoryDef(
                    id = "biz_all",
                    nameBn = "দোকান, অফিস ও অনলাইন ব্যবসা",
                    nameEn = "Shop, Office & Online Business",
                    tasks = listOf(
                        task("b_1", "দোকান খোলার সময়", "Open the shop"),
                        task("b_2", "দোকান বন্ধ করার সময়", "Close the shop"),
                        task("b_3", "কর্মচারীদের বেতন দেওয়া", "Pay staff salaries", isFinancial = true),
                        task("b_4", "দোকান ভাড়া দেওয়া", "Pay shop rent", isFinancial = true),
                        task("b_5", "দোকানের বিদ্যুৎ বিল", "Shop electricity bill", isFinancial = true),
                        task("b_6", "সরবরাহকারীর টাকা পরিশোধ", "Pay supplier dues", isFinancial = true),
                        task("b_7", "কাস্টমারের বকেয়া টাকা আদায়", "Collect customer dues", isFinancial = true),
                        task("b_8", "নতুন পণ্য অর্ডার করা", "Order new stock"),
                        task("b_9", "পণ্যের স্টক শেষ হওয়ার আগে অর্ডার", "Reorder before stock runs out"),
                        task("b_10", "মেয়াদোত্তীর্ণ পণ্য পরীক্ষা", "Check expired products"),
                        task("b_11", "পণ্যের দাম আপডেট", "Update product prices"),
                        task("b_12", "বিক্রির হিসাব করা", "Calculate daily sales", isFinancial = true),
                        task("b_13", "লাভ-লোকসানের হিসাব করা", "Calculate profit & loss", isFinancial = true),
                        task("b_14", "কর্মচারীদের উপস্থিতি পরীক্ষা", "Check staff attendance"),
                        task("b_15", "কর্মচারীদের ছুটির হিসাব", "Track staff leaves"),
                        task("b_16", "ফেসবুক ইনবক্সের উত্তর", "Reply to Facebook inbox"),
                        task("b_17", "পেজের কমেন্টের উত্তর", "Reply to page comments"),
                        task("b_18", "কাস্টমারের অর্ডার কনফার্ম", "Confirm customer order"),
                        task("b_19", "পণ্য ডেলিভারি নিশ্চিত করা", "Confirm product delivery"),
                        task("b_20", "রিটার্ন পণ্য সংগ্রহ", "Collect returned parcel"),
                        task("b_21", "কাস্টমারকে ফলোআপ কল", "Customer follow-up call"),
                        task("b_22", "বিজ্ঞাপনের বাজেট পরীক্ষা", "Check ad budget", isFinancial = true),
                        task("b_23", "ফেসবুক বিজ্ঞাপনের মেয়াদ", "Facebook ad expiry"),
                        task("b_24", "ডোমেইন ও হোস্টিং নবায়ন", "Renew domain & hosting", isFinancial = true),
                        task("b_25", "ট্রেড লাইসেন্স নবায়ন", "Renew trade license", isFinancial = true),
                        task("b_26", "ট্যাক্স ও ভ্যাটের নির্ধারিত কাজ", "Tax & VAT deadline", isFinancial = true),
                        task("b_27", "মাসিক ব্যবসার রিপোর্ট", "Monthly business report"),
                        task("b_28", "কর্মচারীদের মিটিং", "Staff meeting"),
                        task("b_29", "নতুন পণ্যের পরিকল্পনা", "Plan new products"),
                        task("b_30", "ব্যবসার বকেয়া হিসাব", "Review business dues", isFinancial = true),
                    ),
                ),
            ),
        ),

        // CATEGORY 9: শিক্ষার্থী ও অভিভাবক (Education & Students)
        CategoryDef(
            id = "education",
            nameBn = "শিক্ষার্থী ও অভিভাবক",
            nameEn = "Education & Students",
            iconKey = "school",
            defaultRepeat = RepeatType.DAILY,
            subcategories = listOf(
                SubcategoryDef(
                    id = "edu_all",
                    nameBn = "স্কুল, পরীক্ষা ও পড়াশোনা",
                    nameEn = "School, Exams & Study",
                    tasks = listOf(
                        task("e_1", "স্কুলে যাওয়ার সময়", "Time to go to school"),
                        task("e_2", "স্কুলের হোমওয়ার্ক", "School homework"),
                        task("e_3", "পরীক্ষার প্রস্তুতি", "Exam preparation"),
                        task("e_4", "পরীক্ষার তারিখ", "Exam date"),
                        task("e_5", "পরীক্ষার ফি জমা", "Submit exam fee", isFinancial = true),
                        task("e_6", "স্কুলের বেতন", "Pay school fee", isFinancial = true),
                        task("e_7", "কোচিংয়ের সময়", "Coaching class time"),
                        task("e_8", "প্রাইভেট শিক্ষকের সময়", "Private tutor time"),
                        task("e_9", "অ্যাসাইনমেন্ট জমা", "Submit assignment"),
                        task("e_10", "প্রজেক্ট জমা", "Submit project"),
                        task("e_11", "বই কেনা", "Buy books"),
                        task("e_12", "খাতা কেনা", "Buy notebooks"),
                        task("e_13", "স্কুলের পোশাক কেনা", "Buy school uniform"),
                        task("e_14", "স্কুলের প্রয়োজনীয় অনুষ্ঠান বা সভায় উপস্থিত থাকা", "Attend school meeting/program"),
                        task("e_15", "স্কুলের অভিভাবক সভা", "Parent-teacher meeting"),
                        task("e_16", "পরীক্ষার প্রবেশপত্র সংগ্রহ", "Collect exam admit card"),
                        task("e_17", "পরীক্ষার রেজাল্ট দেখা", "Check exam result"),
                        task("e_18", "ভর্তি ফরম পূরণ", "Fill admission form"),
                        task("e_19", "বৃত্তির আবেদন", "Apply for scholarship"),
                        task("e_20", "লাইব্রেরির বই ফেরত দেওয়া", "Return library books"),
                        task("e_21", "অনলাইন ক্লাসের সময়", "Online class time"),
                        task("e_22", "পড়ার রুটিন অনুসরণ", "Follow study routine"),
                        task("e_23", "সন্তানের স্কুলের ব্যাগ পরীক্ষা", "Check child's school bag"),
                        task("e_24", "সন্তানের টিফিন প্রস্তুত করা", "Prepare child's tiffin"),
                        task("e_25", "স্কুলের প্রয়োজনীয় কাগজপত্র জমা", "Submit school documents"),
                    ),
                ),
            ),
        ),

        // CATEGORY 10: স্বাস্থ্য ও চিকিৎসা (Health & Medical)
        CategoryDef(
            id = "health",
            nameBn = "স্বাস্থ্য ও চিকিৎসা",
            nameEn = "Health & Medical",
            iconKey = "medical_services",
            defaultRepeat = RepeatType.DAILY,
            isMedicalCategory = true,
            subcategories = listOf(
                SubcategoryDef(
                    id = "health_all",
                    nameBn = "ওষুধ, পরীক্ষা ও চিকিৎসকের নির্দেশনা",
                    nameEn = "Medicine, Tests & Checkups",
                    tasks = listOf(
                        task("h_1", "সকালের ওষুধ", "Morning medicine", isMedical = true),
                        task("h_2", "দুপুরের ওষুধ", "Afternoon medicine", isMedical = true),
                        task("h_3", "রাতের ওষুধ", "Night medicine", isMedical = true),
                        task("h_4", "খাবারের আগে ওষুধ", "Medicine before food", isMedical = true),
                        task("h_5", "খাবারের পরে ওষুধ", "Medicine after food", isMedical = true),
                        task("h_6", "চিকিৎসকের নির্দেশিত ইনসুলিনের সময়", "Prescribed insulin time", isMedical = true),
                        task("h_7", "রক্তচাপ মাপা", "Measure blood pressure", isMedical = true),
                        task("h_8", "রক্তে শর্করা পরীক্ষা", "Check blood sugar", isMedical = true),
                        task("h_9", "ডাক্তারের পরামর্শ অনুযায়ী ওজন মাপা", "Weight check (per doctor)", isMedical = true),
                        task("h_10", "পানি পান করার বিরতি", "Water drinking break", isMedical = true),
                        task("h_11", "চোখের ড্রপ দেওয়া", "Use eye drops", isMedical = true),
                        task("h_12", "চিকিৎসকের নির্দেশিত ইনহেলার ব্যবহারের সময়", "Prescribed inhaler time", isMedical = true),
                        task("h_13", "ফিজিওথেরাপির সময়", "Physiotherapy time", isMedical = true),
                        task("h_14", "ব্যায়ামের সময়", "Exercise time", isMedical = true),
                        task("h_15", "হাঁটার সময়", "Walking time", isMedical = true),
                        task("h_16", "মেডিকেল রিপোর্ট সংগ্রহ", "Collect medical report", isMedical = true),
                        task("h_17", "ল্যাব টেস্টের তারিখ", "Lab test date", isMedical = true),
                        task("h_18", "ডাক্তারের ফলোআপ", "Doctor follow-up", isMedical = true),
                        task("h_19", "শিশুর টিকা দেওয়ার তারিখ", "Child vaccination date", isMedical = true),
                        task("h_20", "শিশুর ওজন ও উচ্চতা মাপা", "Measure child weight & height", isMedical = true),
                        task("h_21", "ওষুধ শেষ হওয়ার আগে নতুন ওষুধ কেনা", "Refill medicine before empty", isMedical = true),
                        task("h_22", "প্রেসক্রিপশনের ফলোআপ", "Prescription follow-up", isMedical = true),
                        task("h_23", "দাঁতের চিকিৎসার পরবর্তী অ্যাপয়েন্টমেন্ট", "Next dental appointment", isMedical = true),
                        task("h_24", "চোখের চশমা পরীক্ষা", "Eye glasses checkup", isMedical = true),
                        task("h_25", "নির্ধারিত স্বাস্থ্য পরীক্ষার তারিখ", "Scheduled health test date", isMedical = true),
                    ),
                ),
            ),
        ),

        // CATEGORY 11: মোবাইল, কম্পিউটার ও ডিজিটাল কাজ (Technology & Digital Tasks)
        CategoryDef(
            id = "digital",
            nameBn = "মোবাইল ও ডিজিটাল কাজ",
            nameEn = "Mobile & Digital",
            iconKey = "devices",
            defaultRepeat = RepeatType.ONCE,
            subcategories = listOf(
                SubcategoryDef(
                    id = "digital_all",
                    nameBn = "ডিভাইস, ইন্টারনেট ও অনলাইন কনটেন্ট",
                    nameEn = "Devices, Internet & Content",
                    tasks = listOf(
                        task("dg_1", "মোবাইল চার্জ দেওয়া", "Charge mobile phone"),
                        task("dg_2", "পাওয়ার ব্যাংক চার্জ দেওয়া", "Charge power bank"),
                        task("dg_3", "ল্যাপটপ চার্জ দেওয়া", "Charge laptop"),
                        task("dg_4", "মোবাইলের ডেটা প্যাক কেনা", "Buy mobile data pack", isFinancial = true),
                        task("dg_5", "ইন্টারনেট প্যাক নবায়ন", "Renew internet pack", isFinancial = true),
                        task("dg_6", "মোবাইলের ব্যালেন্স রিচার্জ", "Recharge mobile balance", isFinancial = true),
                        task("dg_7", "সিমের মেয়াদ পরীক্ষা", "Check SIM validity"),
                        task("dg_8", "ডোমেইন নবায়ন", "Renew domain", isFinancial = true),
                        task("dg_9", "ওয়েবসাইট হোস্টিং নবায়ন", "Renew website hosting", isFinancial = true),
                        task("dg_10", "SSL সার্টিফিকেটের মেয়াদ পরীক্ষা", "Check SSL certificate expiry"),
                        task("dg_11", "ওয়েবসাইট ব্যাকআপ", "Website backup"),
                        task("dg_12", "ফেসবুক পেজের কনটেন্ট আপলোড", "Upload Facebook page content"),
                        task("dg_13", "ইউটিউব ভিডিও আপলোড", "Upload YouTube video"),
                        task("dg_14", "ভিডিও এডিটিং শেষ করা", "Finish video editing"),
                        task("dg_15", "ভিডিও প্রকাশের সময়", "Video publish time"),
                        task("dg_16", "ভিডিওর থাম্বনেইল তৈরি", "Create video thumbnail"),
                        task("dg_17", "কনটেন্টের স্ক্রিপ্ট লেখা", "Write content script"),
                        task("dg_18", "ইমেইলের উত্তর দেওয়া", "Reply to emails"),
                        task("dg_19", "গুরুত্বপূর্ণ ফাইল ব্যাকআপ", "Back up important files"),
                        task("dg_20", "ক্লাউড স্টোরেজ পরীক্ষা", "Check cloud storage"),
                        task("dg_21", "অ্যাপের সাবস্ক্রিপশন বাতিল করা", "Cancel app subscription", isFinancial = true),
                        task("dg_22", "অনলাইন সাবস্ক্রিপশন নবায়ন", "Renew online subscription", isFinancial = true),
                        task("dg_23", "পাসওয়ার্ড আপডেটের নির্ধারিত কাজ", "Scheduled password update"),
                        task("dg_24", "ওয়েবসাইটের নিরাপত্তা পরীক্ষা", "Website security check"),
                        task("dg_25", "ডিভাইসের সফটওয়্যার আপডেট পরীক্ষা", "Check software updates"),
                    ),
                ),
            ),
        ),

        // CATEGORY 12: ধর্মীয় ও ব্যক্তিগত আমল (Personal Routine)
        CategoryDef(
            id = "faith",
            nameBn = "ধর্মীয় ও ব্যক্তিগত আমল",
            nameEn = "Spiritual & Personal Routine",
            iconKey = "auto_stories",
            defaultRepeat = RepeatType.DAILY,
            subcategories = listOf(
                SubcategoryDef(
                    id = "faith_all",
                    nameBn = "ইবাদত, দোয়া ও ভালো কাজ",
                    nameEn = "Prayers, Duas & Good Deeds",
                    tasks = listOf(
                        task("f_1", "পাঁচ ওয়াক্ত নামাজ", "Five daily prayers"),
                        task("f_2", "কুরআন তিলাওয়াত", "Recite the Quran"),
                        task("f_3", "সকালের আজকার", "Morning Azkar"),
                        task("f_4", "সন্ধ্যার আজকার", "Evening Azkar"),
                        task("f_5", "ঘুমানোর আগের দোয়া", "Dua before sleeping"),
                        task("f_6", "ঘুম থেকে ওঠার দোয়া", "Dua after waking up"),
                        task("f_7", "খাবারের আগের দোয়া", "Dua before meal"),
                        task("f_8", "খাবারের পরের দোয়া", "Dua after meal"),
                        task("f_9", "নিয়মিত ইস্তিগফার", "Regular Istighfar"),
                        task("f_10", "দরুদ পাঠ", "Send Durood"),
                        task("f_11", "প্রতিদিনের জিকির", "Daily Dhikr"),
                        task("f_12", "সোমবার ও বৃহস্পতিবারের নফল রোজার স্মরণ", "Mon & Thu Sunnah fasting reminder"),
                        task("f_13", "আইয়ামে বিজের রোজার স্মরণ", "Ayyam al-Beed fasting reminder"),
                        task("f_14", "রমজানের প্রস্তুতি", "Preparation for Ramadan"),
                        task("f_15", "রমজানের দৈনন্দিন রুটিন", "Daily Ramadan routine"),
                        task("f_16", "জুমার দিনের কাজ", "Friday Sunnah tasks"),
                        task("f_17", "কুরআন শেখার সময়", "Quran learning time"),
                        task("f_18", "সন্তানকে কুরআন শেখানো", "Teach Quran to child"),
                        task("f_19", "নিয়মিত দান করা", "Regular charity", isFinancial = true),
                        task("f_20", "যাকাতের হিসাব করা", "Calculate Zakat", isFinancial = true),
                        task("f_21", "আত্মীয়তার সম্পর্ক রক্ষা", "Maintain family ties"),
                        task("f_22", "অসুস্থ ব্যক্তিকে দেখতে যাওয়া", "Visit a sick person"),
                        task("f_23", "জানাজার খবর ও অংশগ্রহণ", "Attend funeral prayer (Janazah)"),
                        task("f_24", "রমজানে কুরআন খতমের পরিকল্পনা", "Ramadan Quran completion plan"),
                    ),
                ),
            ),
        ),

        // CATEGORY 13: ব্যক্তিগত কাস্টম রিমাইন্ডার (Custom Reminders)
        CategoryDef(
            id = "custom",
            nameBn = "ব্যক্তিগত কাস্টম রিমাইন্ডার",
            nameEn = "Custom Reminders",
            iconKey = "edit_note",
            defaultRepeat = RepeatType.ONCE,
            subcategories = listOf(
                SubcategoryDef(
                    id = "custom_all",
                    nameBn = "নিজের মতো যেকোনো কাজ",
                    nameEn = "Any Personal Task",
                    tasks = listOf(
                        task("cu_1", "কাউকে কোনো তথ্য জানানো", "Share info with someone", isCustom = true),
                        task("cu_2", "গুরুত্বপূর্ণ কাগজ সংগ্রহ করা", "Collect important papers", isCustom = true),
                        task("cu_3", "কোনো জিনিস কিনে আনা", "Buy something needed", isCustom = true),
                        task("cu_4", "কারও সঙ্গে প্রয়োজনীয় দেখা করা", "Important meeting with someone", isCustom = true),
                        task("cu_5", "কোনো কাজের ফলোআপ করা", "Follow up on a task", isCustom = true),
                        task("cu_6", "কোনো পরিকল্পনা বাস্তবায়ন করা", "Execute a personal plan", isCustom = true),
                        task("cu_7", "কোনো প্রতিশ্রুতি পূরণ করা", "Fulfill a promise", isCustom = true),
                        task("cu_8", "নিজের জন্য নির্ধারিত ব্যক্তিগত লক্ষ্য", "Personal goal reminder", isCustom = true),
                        task("cu_9", "অন্যান্য যেকোনো কাজ", "Any other custom task", isCustom = true),
                    ),
                ),
            ),
        ),
    )
}

data class SearchTaskResult(
    val category: CategoryDef,
    val subcategory: SubcategoryDef,
    val task: TaskTemplate,
)

object CategoryCatalog {
    val allCategories: List<CategoryDef> = CategoryCatalogPart1.categories + CategoryCatalogPart2.categories

    fun categoryById(id: String): CategoryDef =
        allCategories.firstOrNull { it.id == id } ?: allCategories.last()

    fun totalPredefinedTaskCount(): Int =
        allCategories.sumOf { cat -> cat.subcategories.sumOf { it.tasks.size } }

    fun mergeWithCustomTasks(
        customTasks: List<CustomTaskEntity>,
    ): List<CategoryDef> {
        if (customTasks.isEmpty()) return allCategories
        val overrideMap = customTasks.filter { it.isOverride }.associateBy { it.taskKey }
        val additionsBySub = customTasks.filter { !it.isOverride }.groupBy { "${it.categoryId}|${it.subcategoryId}" }
        return allCategories.map { cat ->
            cat.copy(
                subcategories = cat.subcategories.map { sub ->
                    val updatedPredefined = sub.tasks.map { t ->
                        val ov = overrideMap[t.id]
                        if (ov != null) {
                            t.copy(titleBn = ov.titleBn, titleEn = ov.titleEn)
                        } else {
                            t
                        }
                    }
                    val extras = additionsBySub["${cat.id}|${sub.id}"].orEmpty().map { extra ->
                        TaskTemplate(
                            id = extra.taskKey,
                            titleBn = extra.titleBn,
                            titleEn = extra.titleEn,
                            isFinancial = extra.isFinancial || cat.isFinancialCategory,
                            isMedical = extra.isMedical || cat.isMedicalCategory,
                            isCustom = true,
                        )
                    }
                    sub.copy(tasks = updatedPredefined + extras)
                },
            )
        }
    }

    fun searchTasks(
        query: String,
        categories: List<CategoryDef> = allCategories,
    ): List<SearchTaskResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val results = mutableListOf<SearchTaskResult>()
        for (cat in categories) {
            for (sub in cat.subcategories) {
                for (task in sub.tasks) {
                    if (
                        task.titleBn.lowercase().contains(q) ||
                        task.titleEn.lowercase().contains(q) ||
                        sub.nameBn.lowercase().contains(q) ||
                        sub.nameEn.lowercase().contains(q) ||
                        cat.nameBn.lowercase().contains(q) ||
                        cat.nameEn.lowercase().contains(q)
                    ) {
                        results.add(SearchTaskResult(cat, sub, task))
                    }
                }
            }
        }
        return results
    }
}
