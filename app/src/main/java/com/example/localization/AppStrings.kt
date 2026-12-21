package com.example.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.MedicineCategory

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    BN("bn", "বাংলা")
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

object AppStrings {
    fun appName(lang: AppLanguage) = "SUPPLEMENT"
    fun tagline(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "One Medicine Database. Everyone Connected."
        AppLanguage.BN -> "একটি ওষুধের ডেটাবেস। সবাই সংযুক্ত।"
    }

    // Navigation Tabs
    fun navHome(lang: AppLanguage) = if (lang == AppLanguage.EN) "Home" else "হোম"
    fun navSearch(lang: AppLanguage) = if (lang == AppLanguage.EN) "Search" else "খুঁজুন"
    fun navAdd(lang: AppLanguage) = if (lang == AppLanguage.EN) "Add" else "যোগ করুন"
    fun navUpdates(lang: AppLanguage) = if (lang == AppLanguage.EN) "Updates" else "আপডেট"
    fun navProfile(lang: AppLanguage) = if (lang == AppLanguage.EN) "Profile" else "প্রোফাইল"

    // Auth
    fun signInWithGoogle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Sign in with Google" else "Google দিয়ে সাইন ইন করুন"
    fun signInSubtitle(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Access the live shared medicine directory, contribute records, and sync updates across all devices."
        AppLanguage.BN -> "লাইভ শেয়ার্ড ওষুধের তথ্যভাণ্ডার ব্যবহার করুন, নতুন তথ্য যোগ করুন এবং সব ডিভাইসে সিঙ্ক করুন।"
    }
    fun featureLiveSync(lang: AppLanguage) = if (lang == AppLanguage.EN) "Live Cloud Sync & Offline Cache" else "লাইভ ক্লাউড সিঙ্ক ও অফলাইন ক্যাশ"
    fun featureDuplicateGuard(lang: AppLanguage) = if (lang == AppLanguage.EN) "Smart Duplicate Prevention" else "ডুপ্লিকেট প্রতিরোধ ব্যবস্থা"
    fun featureAutoPrice(lang: AppLanguage) = if (lang == AppLanguage.EN) "Automatic Per-Piece Pricing" else "স্বয়ংক্রিয় প্রতি পিস মূল্য হিসাব"

    // Home
    fun searchPlaceholder(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Search name, generic, company, strength..."
        AppLanguage.BN -> "ওষুধের নাম, জেনেরিক, কোম্পানি বা মাত্রা খুঁজুন..."
    }
    fun addNewMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "Add New Medicine" else "নতুন ওষুধ যোগ করুন"
    fun totalMedicines(lang: AppLanguage) = if (lang == AppLanguage.EN) "Total Medicines" else "মোট ওষুধ"
    fun categories(lang: AppLanguage) = if (lang == AppLanguage.EN) "Categories" else "ক্যাটাগরি"
    fun recentlyAdded(lang: AppLanguage) = if (lang == AppLanguage.EN) "Recently Added" else "সম্প্রতি যোগ করা"
    fun recentlyUpdated(lang: AppLanguage) = if (lang == AppLanguage.EN) "Recently Updated" else "সম্প্রতি আপডেট করা"
    fun popularMedicines(lang: AppLanguage) = if (lang == AppLanguage.EN) "Popular Medicines" else "জনপ্রিয় ওষুধ"
    fun seeAll(lang: AppLanguage) = if (lang == AppLanguage.EN) "See All" else "সব দেখুন"
    fun liveConnected(lang: AppLanguage) = if (lang == AppLanguage.EN) "Live Sync" else "লাইভ সিঙ্ক"
    fun perPieceShort(lang: AppLanguage) = if (lang == AppLanguage.EN) "/ pc" else "/ পিস"
    fun perBoxShort(lang: AppLanguage) = if (lang == AppLanguage.EN) "/ box" else "/ বক্স"
    fun pcsPerBoxLabel(lang: AppLanguage, count: Int) = if (lang == AppLanguage.EN) "$count pcs/box" else "$count পিস/বক্স"

    // Search
    fun searchTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Search Medicines" else "ওষুধ অনুসন্ধান"
    fun allCategories(lang: AppLanguage) = if (lang == AppLanguage.EN) "All" else "সব"
    fun suggestionsLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Suggestions" else "প্রস্তাবনা"
    fun resultsCount(lang: AppLanguage, count: Int) = if (lang == AppLanguage.EN) "$count medicines found" else "$count টি ওষুধ পাওয়া গেছে"
    fun noMedicinesTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "No medicines yet" else "কোনো ওষুধ পাওয়া যায়নি"
    fun noMedicinesHint(lang: AppLanguage) = if (lang == AppLanguage.EN) "Try another keyword or add the first medicine to the shared database." else "অন্য শব্দ দিয়ে খুঁজুন অথবা নতুন ওষুধ যোগ করুন।"

    // Add / Edit Form
    fun addMedicineTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Add New Medicine" else "নতুন ওষুধ যোগ করুন"
    fun editMedicineTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Edit Medicine" else "ওষুধের তথ্য সম্পাদনা"
    fun medicineNameLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Medicine Name *" else "ওষুধের নাম *"
    fun genericNameLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Generic Name *" else "জেনেরিক নাম *"
    fun strengthLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Strength (e.g. 500 mg) *" else "মাত্রা (যেমন ৫০০ মি.গ্রা.) *"
    fun companyNameLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Company Name *" else "কোম্পানির নাম *"
    fun categoryLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Category *" else "ক্যাটাগরি *"
    fun piecesPerBoxLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Pieces per Box *" else "প্রতি বক্সে পিস সংখ্যা *"
    fun boxPriceLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Box Price (BDT) *" else "বক্সের দাম (টাকা) *"
    fun pricePerPieceAuto(lang: AppLanguage) = if (lang == AppLanguage.EN) "Calculated Price per Piece" else "স্বয়ংক্রিয় প্রতি পিস মূল্য"
    fun formulaLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Formula: Box Price ÷ Pieces per Box" else "সূত্র: বক্সের দাম ÷ প্রতি বক্সে পিস"
    fun descriptionLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Description (Optional)" else "বিবরণ (ঐচ্ছিক)"
    fun saveMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "Save to Database" else "ডেটাবেসে সংরক্ষণ করুন"
    fun updateMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "Save Changes" else "পরিবর্তন সংরক্ষণ করুন"

    // Duplicate Alert
    fun duplicateTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Medicine Already Exists" else "এই ওষুধটি ইতিমধ্যেই আছে"
    fun duplicateMessage(lang: AppLanguage) = if (lang == AppLanguage.EN) {
        "A matching medicine with the same name, generic, strength, company, and category is already in the central database."
    } else {
        "একই নাম, জেনেরিক, মাত্রা, কোম্পানি এবং ক্যাটাগরির একটি ওষুধ ইতিমধ্যেই ডেটাবেসে সংরক্ষিত আছে।"
    }
    fun viewExistingMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "View Existing Record" else "বিদ্যমান তথ্য দেখুন"
    fun dismiss(lang: AppLanguage) = if (lang == AppLanguage.EN) "Dismiss" else "বন্ধ করুন"

    // Details
    fun detailsTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Medicine Details" else "ওষুধের বিস্তারিত"
    fun generic(lang: AppLanguage) = if (lang == AppLanguage.EN) "Generic" else "জেনেরিক"
    fun strength(lang: AppLanguage) = if (lang == AppLanguage.EN) "Strength" else "মাত্রা"
    fun company(lang: AppLanguage) = if (lang == AppLanguage.EN) "Company" else "কোম্পানি"
    fun category(lang: AppLanguage) = if (lang == AppLanguage.EN) "Category" else "ক্যাটাগরি"
    fun boxPrice(lang: AppLanguage) = if (lang == AppLanguage.EN) "Box Price" else "বক্স মূল্য"
    fun piecesPerBox(lang: AppLanguage) = if (lang == AppLanguage.EN) "Pieces / Box" else "পিস / বক্স"
    fun pricePerPiece(lang: AppLanguage) = if (lang == AppLanguage.EN) "Price / Piece" else "প্রতি পিস মূল্য"
    fun description(lang: AppLanguage) = if (lang == AppLanguage.EN) "Description" else "বিবরণ"
    fun addedBy(lang: AppLanguage) = if (lang == AppLanguage.EN) "Added By" else "যোগ করেছেন"
    fun dateAdded(lang: AppLanguage) = if (lang == AppLanguage.EN) "Date Added" else "যোগের তারিখ"
    fun lastUpdated(lang: AppLanguage) = if (lang == AppLanguage.EN) "Last Updated" else "সর্বশেষ আপডেট"
    fun updatedBy(lang: AppLanguage) = if (lang == AppLanguage.EN) "Updated By" else "আপডেট করেছেন"
    fun editHistory(lang: AppLanguage) = if (lang == AppLanguage.EN) "Edit History" else "সম্পাদনার ইতিহাস"
    fun editMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "Edit" else "সম্পাদনা"
    fun deleteMedicine(lang: AppLanguage) = if (lang == AppLanguage.EN) "Delete" else "মুছুন"
    fun suggestUpdate(lang: AppLanguage) = if (lang == AppLanguage.EN) "Suggest Price/Info Update" else "আপডেট প্রস্তাব করুন"
    fun communitySuggestions(lang: AppLanguage) = if (lang == AppLanguage.EN) "Pending Suggestions" else "অপেক্ষমান প্রস্তাবনা"
    fun applySuggestion(lang: AppLanguage) = if (lang == AppLanguage.EN) "Apply" else "প্রয়োগ করুন"
    fun dismissSuggestion(lang: AppLanguage) = if (lang == AppLanguage.EN) "Dismiss" else "বাতিল"
    fun protectedRecordNote(lang: AppLanguage) = if (lang == AppLanguage.EN) {
        "Only the original contributor or an admin can edit/delete directly. You can submit an update suggestion below."
    } else {
        "শুধুমাত্র মূল অবদানকারী বা অ্যাডমিন সরাসরি সম্পাদনা/মুছতে পারবেন। আপনি নিচে আপডেট প্রস্তাব পাঠাতে পারেন।"
    }

    // Updates Tab
    fun updatesTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Community Updates" else "কমিউনিটি আপডেট"
    fun filterAll(lang: AppLanguage) = if (lang == AppLanguage.EN) "All Activity" else "সব কার্যক্রম"
    fun filterNew(lang: AppLanguage) = if (lang == AppLanguage.EN) "New Additions" else "নতুন সংযোজন"
    fun filterEdited(lang: AppLanguage) = if (lang == AppLanguage.EN) "Updated Records" else "আপডেটকৃত তথ্য"

    // Profile Tab
    fun profileTitle(lang: AppLanguage) = if (lang == AppLanguage.EN) "Profile & Settings" else "প্রোফাইল ও সেটিংস"
    fun languageSetting(lang: AppLanguage) = if (lang == AppLanguage.EN) "App Language" else "অ্যাপের ভাষা"
    fun contributionsLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Added" else "যোগ করেছেন"
    fun editsLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Edits" else "সম্পাদনা"
    fun savedLabel(lang: AppLanguage) = if (lang == AppLanguage.EN) "Saved" else "সংরক্ষিত"
    fun myContributions(lang: AppLanguage) = if (lang == AppLanguage.EN) "My Contributed Medicines" else "আমার যোগ করা ওষুধ"
    fun savedBookmarks(lang: AppLanguage) = if (lang == AppLanguage.EN) "Saved Medicines" else "সংরক্ষিত ওষুধ"
    fun signOut(lang: AppLanguage) = if (lang == AppLanguage.EN) "Sign Out" else "সাইন আউট"

    fun categoryLabel(category: MedicineCategory, lang: AppLanguage): String =
        if (lang == AppLanguage.EN) category.displayNameEn else category.displayNameBn
}
