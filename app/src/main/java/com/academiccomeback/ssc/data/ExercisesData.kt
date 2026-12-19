package com.academiccomeback.ssc.data

import com.academiccomeback.ssc.model.ExerciseItem

object ExercisesData {
    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem(
            id = "pushup",
            name = "পুশ-আপ (Push-ups)",
            category = "হোম ওয়ার্কআউট",
            animKey = "pushup",
            durationSec = 45,
            repsText = "৩ সেট × ১০–১৫ বার",
            benefit = "বুক, কাঁধ, হাতের শক্তি ও আত্মবিশ্বাস বাড়ায়",
            steps = listOf(
                "দুই হাত কাঁধের চেয়ে সামান্য বেশি চওড়া করে মেঝেতে রাখো।",
                "মাথা থেকে পা পর্যন্ত শরীর একদম সোজা রাখো।",
                "শ্বাস নিয়ে বুক নিচে নামাও, শ্বাস ছেড়ে উপরে ওঠো।"
            ),
            noEquipmentNote = "যন্ত্রপাতি ছাড়াই শুধু সমতল মেঝেতে।"
        ),
        ExerciseItem(
            id = "squat",
            name = "স্কোয়াট (Squats)",
            category = "হোম ওয়ার্কআউট",
            animKey = "squat",
            durationSec = 50,
            repsText = "৩ সেট × ১৫–২০ বার",
            benefit = "পায়ের পেশি শক্ত করে ও মস্তিষ্কে রক্ত সঞ্চালন বাড়ায়",
            steps = listOf(
                "পা দুটো কাঁধের সমান দূরত্বে রেখে বুক উঁচু করো।",
                "চেয়ারে বসার মতো করে নিতম্ব পেছনে নামাও।",
                "গোড়ালিতে চাপ দিয়ে ধীরে ধীরে সোজা হয়ে দাঁড়াও।"
            ),
            noEquipmentNote = "পড়ার বিরতিতে করলে ঘুম ভাব দূর হয়।"
        ),
        ExerciseItem(
            id = "plank",
            name = "প্ল্যাঙ্ক (Plank Hold)",
            category = "হোম ওয়ার্কআউট",
            animKey = "plank",
            durationSec = 40,
            repsText = "৩ সেট × ৩০–৪৫ সেকেন্ড",
            benefit = "কোর মজবুত করে ও মেরুদণ্ডের ভঙ্গি সোজা রাখে",
            steps = listOf(
                "কনুই ও পায়ের আঙুলের ওপর ভর দিয়ে শরীর তোলো।",
                "পেট ও কোমর টানটান রেখে এক সরলরেখায় ধরো।",
                "স্বাভাবিকভাবে শ্বাস নাও।"
            ),
            noEquipmentNote = "চেয়ারে বসে পড়ার ক্লান্তি কমায়।"
        ),
        ExerciseItem(
            id = "jumping_jack",
            name = "জাম্পিং জ্যাক (Jumping Jacks)",
            category = "হোম ওয়ার্কআউট",
            animKey = "jumping_jack",
            durationSec = 45,
            repsText = "৩ সেট × ৩০–৪০ সেকেন্ড",
            benefit = "অলসতা ও স্ট্রেস তাৎক্ষণিক দূর করে",
            steps = listOf(
                "সোজা হয়ে দাঁড়িয়ে হাত শরীরের পাশে রাখো।",
                "লাফিয়ে দুই পা ছড়িয়ে দুই হাত মাথার উপরে তোলো।",
                "ছন্দ বজায় রেখে শুরুর অবস্থানে ফিরে আসো।"
            ),
            noEquipmentNote = "সকালে পড়ার আগে দারুণ এনার্জি দেয়।"
        ),
        ExerciseItem(
            id = "pranayama",
            name = "বক্স ব্রিদিং / প্রাণায়াম",
            category = "ইয়োগা",
            animKey = "pranayama",
            durationSec = 60,
            repsText = "৫–৮ মিনিট (৪-৪-৪-৪)",
            benefit = "পরীক্ষার ভয় কমায় ও স্মৃতিশক্তি তীক্ষ্ণ করে",
            steps = listOf(
                "মেরুদণ্ড সোজা করে চোখ বন্ধ করে বসো।",
                "৪ সেকেন্ড শ্বাস নাও, ৪ সেকেন্ড ধরে রাখো।",
                "৪ সেকেন্ড ধীরে ছাড়ো এবং ৪ সেকেন্ড থামো।"
            ),
            noEquipmentNote = "পরীক্ষার হলে ঢোকার আগে সেরা।"
        ),
        ExerciseItem(
            id = "cobra_stretch",
            name = "ভুজঙ্গাসন (Cobra Stretch)",
            category = "ইয়োগা",
            animKey = "cobra_stretch",
            durationSec = 40,
            repsText = "৩ বার × ১৫–২০ সেকেন্ড",
            benefit = "ঘাড় ও পিঠের ব্যথা দূর করে",
            steps = listOf(
                "উপুড় হয়ে শুয়ে হাতের তালু কাঁধের নিচে রাখো।",
                "শ্বাস নিয়ে মাথা ও বুক উপরে তোলো।",
                "১৫–২০ সেকেন্ড ধরে রেখে ধীরে নামো।"
            ),
            noEquipmentNote = "চাদর বা মাদুরে সহজেই করা যায়।"
        ),
        ExerciseItem(
            id = "tree_pose",
            name = "বৃক্ষাসন (Tree Pose)",
            category = "ইয়োগা",
            animKey = "tree_pose",
            durationSec = 45,
            repsText = "প্রতি পায়ে ২০–৩০ সেকেন্ড",
            benefit = "মনোযোগ (Focus) এবং ভারসাম্য বাড়ায়",
            steps = listOf(
                "সোজা দাঁড়িয়ে সামনের স্থির বিন্দুতে তাকাও।",
                "এক পা ভাঁজ করে অন্য ঊরুর ভেতরে রাখো।",
                "দুই হাত জোড় করে ব্যালেন্স ধরো।"
            ),
            noEquipmentNote = "মন বিক্ষিপ্ত থাকলে ১ মিনিট করো।"
        ),
        ExerciseItem(
            id = "child_pose",
            name = "বালাসন (Child’s Pose)",
            category = "ইয়োগা",
            animKey = "child_pose",
            durationSec = 50,
            repsText = "১–২ মিনিট আরাম করো",
            benefit = "মস্তিষ্কের ক্লান্তি ও মাথাব্যথা কমায়",
            steps = listOf(
                "হাঁটু গেড়ে গোড়ালির ওপর বসো।",
                "সামনে ঝুঁকে কপাল মেঝেতে রাখো।",
                "হাত সামনে লম্বা করে শান্ত শ্বাস নাও।"
            ),
            noEquipmentNote = "ঘুমানোর আগে সেরা রিল্যাক্সেশন।"
        ),
        ExerciseItem(
            id = "mewing",
            name = "মিউইং (Mewing Posture)",
            category = "জলাইন ও ফেস",
            animKey = "mewing",
            durationSec = 60,
            repsText = "সারা দিন অভ্যাস করো",
            benefit = "চোয়াল (Jawline) ও মুখের গড়ন তীক্ষ্ণ করে",
            steps = listOf(
                "ঠোঁট বন্ধ ও দাঁত আলতোভাবে কাছাকাছি রাখো।",
                "পুরো জিহ্বা মুখের উপরের তালুতে লাগিয়ে রাখো।",
                "সবসময় নাক দিয়ে শ্বাস নাও।"
            ),
            noEquipmentNote = "পড়ার সময় সচেতনভাবে অভ্যাস করো।"
        ),
        ExerciseItem(
            id = "chin_tuck",
            name = "চিন টাক (Chin Tucks)",
            category = "জলাইন ও ফেস",
            animKey = "chin_tuck",
            durationSec = 45,
            repsText = "৩ সেট × ১২ বার",
            benefit = "ডাবল চিন কমায় ও জলাইন শার্প করে",
            steps = listOf(
                "সোজা হয়ে বসে সামনে তাকাও।",
                "থুতনি পেছনের দিকে ঠেলে দাও।",
                "৩–৪ সেকেন্ড ধরে রেখে ছেড়ে দাও।"
            ),
            noEquipmentNote = "টেবিলে ঝুঁকে পড়ার ক্ষতি কমায়।"
        ),
        ExerciseItem(
            id = "jaw_clench",
            name = "জলাইন লিফট ও নেক এক্সটেনশন",
            category = "জলাইন ও ফেস",
            animKey = "jaw_clench",
            durationSec = 45,
            repsText = "২ সেট × ১০ বার (৫ সেকেন্ড)",
            benefit = "চোয়ালের নিচের পেশি টানটান করে",
            steps = listOf(
                "মাথা হালকা পেছনে তুলে উপরে তাকাও।",
                "নিচের ঠোঁট উপরের ঠোঁটের ওপর তোলো।",
                "৫ সেকেন্ড ধরে রেখে সোজা করো।"
            ),
            noEquipmentNote = "দাঁতে অতিরিক্ত চাপ দেবে না।"
        ),
        ExerciseItem(
            id = "cheek_lift",
            name = "চিকবোন লিফট (Cheekbone Lift)",
            category = "জলাইন ও ফেস",
            animKey = "cheek_lift",
            durationSec = 40,
            repsText = "২ সেট × ১২ বার",
            benefit = "মুখের ফোলাভাব কমায় ও গালের শেপ সুন্দর করে",
            steps = listOf(
                "ঠোঁট দিয়ে ইংরেজি 'O' আকার করে হালকা হাসো।",
                "গালের পেশি উপরে উঠতে অনুভব করো।",
                "৫ সেকেন্ড ধরে রেখে শিথিল করো।"
            ),
            noEquipmentNote = "সকালে মুখ ধোয়ার পর করতে পারো।"
        ),
        ExerciseItem(
            id = "neck_stretch",
            name = "সাইড নেক জলাইন স্ট্রেচ",
            category = "জলাইন ও ফেস",
            animKey = "neck_stretch",
            durationSec = 45,
            repsText = "দুই পাশে ২ × ১৫ সেকেন্ড",
            benefit = "চোয়ালের পাশের টান কমিয়ে ফেস শেপ সিমেট্রিক রাখে",
            steps = listOf(
                "মাথা ধীরে ধীরে ডান কাঁধের দিকে কাত করো।",
                "চোয়াল হালকা তুলে স্ট্রেচ অনুভব করো।",
                "১৫ সেকেন্ড পর বাম পাশে করো।"
            ),
            noEquipmentNote = "কোনো ঝাঁকুনি ছাড়া শান্তভাবে করো।"
        )
    )
}
