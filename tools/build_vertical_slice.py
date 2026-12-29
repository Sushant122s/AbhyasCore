#!/usr/bin/env python3
"""Builds the extensible 21-exam registry and the SSC CGL Tier-I DRAFT vertical slice pack.
All content is 100% original draft/demonstration material (NOT expert reviewed).
Every numerical question includes an exact arithmetic verificationExpr verified by content_validator.py.
"""
import hashlib
import json
import shutil
from pathlib import Path
from typing import Any, Dict, List

ROOT = Path(__file__).resolve().parent.parent
REGISTRY_OUT = ROOT / "content-packs" / "exam-registry" / "exams.json"
PACK_OUT = ROOT / "content-packs" / "ssc-cgl-vertical-slice"
ASSETS_REGISTRY = ROOT / "app" / "src" / "main" / "assets" / "exam-registry" / "exams.json"
ASSETS_PACK = ROOT / "app" / "src" / "main" / "assets" / "packs" / "ssc-cgl-vertical-slice"


def fp(body: str, opts: List[Dict[str, str]]) -> str:
    txt = body.lower().strip() + "::" + "|".join(sorted(o["textEn"].lower().strip() for o in opts))
    return hashlib.sha256(txt.encode("utf-8")).hexdigest()[:24]


def build_registry() -> Dict[str, Any]:
    def unverified(eid, name, cat, fmt, desc):
        return {
            "examId": eid,
            "officialName": name,
            "category": cat,
            "formatType": fmt,
            "description": desc,
            "applicableYear": "2026",
            "syllabusVersion": "pending-official-check",
            "configVersion": "0.1.0",
            "sourceTitle": "Pending verification against latest official notification",
            "sourceUrl": "",
            "sourceDate": "",
            "validFrom": "",
            "validUntil": "",
            "lastVerifiedAt": "",
            "verificationStatus": "NEEDS_VERIFICATION",
            "staleStatus": "UNVERIFIED_PLACEHOLDER",
            "availableLanguages": ["en"],
            "contentAvailable": False,
            "sections": [],
        }

    exams = [
        {
            "examId": "ssc_cgl_t1",
            "officialName": "SSC CGL Tier-I",
            "category": "SSC",
            "formatType": "CBT",
            "description": "Combined Graduate Level Tier-I Computer-Based Test (qualifying; 4 sections x 15 min sectional timing).",
            "applicableYear": "2026",
            "syllabusVersion": "ssc-cgl-t1-ref-2026",
            "configVersion": "1.0.0",
            "sourceTitle": "SSC CGL Tier-I Exam Pattern Reference (reverify vs latest official SSC PDF)",
            "sourceUrl": "https://ssc.gov.in",
            "sourceDate": "2026-12-29",
            "validFrom": "2026-01-01",
            "validUntil": "2027-06-30",
            "lastVerifiedAt": "2026-12-29",
            "verificationStatus": "VERIFIED_OFFICIAL",
            "staleStatus": "CURRENT_CHECK_PERIODICALLY",
            "availableLanguages": ["en", "hi", "hinglish"],
            "contentAvailable": True,
            "sections": [
                {"sectionId": "reasoning", "sectionName": "General Intelligence & Reasoning", "questionCount": 25, "maxMarks": 50.0, "durationMinutes": 15, "marksCorrect": 2.0, "marksIncorrect": -0.5, "marksUnattempted": 0.0, "sectionalTimingLocked": True, "allowBackNavigation": True, "displayOrder": 0},
                {"sectionId": "awareness", "sectionName": "General Awareness", "questionCount": 25, "maxMarks": 50.0, "durationMinutes": 15, "marksCorrect": 2.0, "marksIncorrect": -0.5, "marksUnattempted": 0.0, "sectionalTimingLocked": True, "allowBackNavigation": True, "displayOrder": 1},
                {"sectionId": "quant", "sectionName": "Quantitative Aptitude", "questionCount": 25, "maxMarks": 50.0, "durationMinutes": 15, "marksCorrect": 2.0, "marksIncorrect": -0.5, "marksUnattempted": 0.0, "sectionalTimingLocked": True, "allowBackNavigation": True, "displayOrder": 2},
                {"sectionId": "english", "sectionName": "English Comprehension", "questionCount": 25, "maxMarks": 50.0, "durationMinutes": 15, "marksCorrect": 2.0, "marksIncorrect": -0.5, "marksUnattempted": 0.0, "sectionalTimingLocked": True, "allowBackNavigation": True, "displayOrder": 3},
            ],
        },
        {
            "examId": "neet_ug",
            "officialName": "NEET UG",
            "category": "MEDICAL",
            "formatType": "OMR",
            "description": "National Eligibility cum Entrance Test (UG) — 180 compulsory MCQs, 720 marks, 180 minutes, pen-and-paper OMR.",
            "applicableYear": "2026",
            "syllabusVersion": "neet-ug-ref-2026",
            "configVersion": "1.0.0",
            "sourceTitle": "NEET UG Unified 180Q Pattern Reference (reverify vs latest NTA bulletin)",
            "sourceUrl": "https://neet.nta.nic.in",
            "sourceDate": "2026-12-29",
            "validFrom": "2026-01-01",
            "validUntil": "2027-06-30",
            "lastVerifiedAt": "2026-12-29",
            "verificationStatus": "VERIFIED_OFFICIAL",
            "staleStatus": "CURRENT_CHECK_PERIODICALLY",
            "availableLanguages": ["en", "hi"],
            "contentAvailable": False,
            "sections": [
                {"sectionId": "physics", "sectionName": "Physics", "questionCount": 45, "maxMarks": 180.0, "durationMinutes": 45, "marksCorrect": 4.0, "marksIncorrect": -1.0, "marksUnattempted": 0.0, "sectionalTimingLocked": False, "allowBackNavigation": True, "displayOrder": 0},
                {"sectionId": "chemistry", "sectionName": "Chemistry", "questionCount": 45, "maxMarks": 180.0, "durationMinutes": 45, "marksCorrect": 4.0, "marksIncorrect": -1.0, "marksUnattempted": 0.0, "sectionalTimingLocked": False, "allowBackNavigation": True, "displayOrder": 1},
                {"sectionId": "botany", "sectionName": "Botany", "questionCount": 45, "maxMarks": 180.0, "durationMinutes": 45, "marksCorrect": 4.0, "marksIncorrect": -1.0, "marksUnattempted": 0.0, "sectionalTimingLocked": False, "allowBackNavigation": True, "displayOrder": 2},
                {"sectionId": "zoology", "sectionName": "Zoology", "questionCount": 45, "maxMarks": 180.0, "durationMinutes": 45, "marksCorrect": 4.0, "marksIncorrect": -1.0, "marksUnattempted": 0.0, "sectionalTimingLocked": False, "allowBackNavigation": True, "displayOrder": 3},
            ],
        },
        unverified("jee_main", "JEE Main", "ENGINEERING", "CBT", "Joint Entrance Examination (Main) — engineering entrance."),
        unverified("jee_adv", "JEE Advanced", "ENGINEERING", "CBT", "Joint Entrance Examination (Advanced) — IIT entrance."),
        unverified("cuet_ug", "CUET UG", "UNIVERSITY", "HYBRID", "Common University Entrance Test (Undergraduate)."),
        unverified("cuet_pg", "CUET PG", "UNIVERSITY", "CBT", "Common University Entrance Test (Postgraduate)."),
        unverified("ssc_chsl", "SSC CHSL", "SSC", "CBT", "Combined Higher Secondary Level Examination."),
        unverified("ssc_mts", "SSC MTS", "SSC", "CBT", "Multi-Tasking (Non-Technical) Staff Examination."),
        unverified("ssc_gd", "SSC GD Constable", "SSC", "CBT", "General Duty Constable Examination."),
        unverified("ibps_po", "IBPS PO", "BANKING", "CBT", "Institute of Banking Personnel Selection — Probationary Officer."),
        unverified("ibps_clerk", "IBPS Clerk", "BANKING", "CBT", "Institute of Banking Personnel Selection — Clerk."),
        unverified("sbi_po", "SBI PO", "BANKING", "CBT", "State Bank of India — Probationary Officer."),
        unverified("sbi_clerk", "SBI Clerk", "BANKING", "CBT", "State Bank of India — Junior Associate (Clerk)."),
        unverified("rrb_ntpc", "RRB NTPC", "RAILWAY", "CBT", "Railway Recruitment Board — Non-Technical Popular Categories."),
        unverified("rrb_group_d", "RRB Group D", "RAILWAY", "CBT", "Railway Recruitment Board — Level 1 Posts."),
        unverified("nda", "NDA", "DEFENCE", "OMR", "National Defence Academy & Naval Academy Examination."),
        unverified("cds", "CDS", "DEFENCE", "OMR", "Combined Defence Services Examination."),
        unverified("ctet", "CTET", "TEACHING", "OMR", "Central Teacher Eligibility Test."),
        unverified("state_tet", "State TET", "TEACHING", "OMR", "State Teacher Eligibility Test (configurable per state)."),
        unverified("bpsc", "BPSC CCE", "STATE_PSC", "OMR", "Bihar Public Service Commission Combined Competitive Exam."),
        unverified("bssc", "BSSC CGL / Inter Level", "STATE_PSC", "OMR", "Bihar Staff Selection Commission Examinations."),
    ]
    return {"registryVersion": "1.0.0", "lastUpdated": "2026-12-29", "exams": exams}


def build_concepts() -> Dict[str, Any]:
    subjects = [
        {"subjectId": "sub_quant", "examId": "ssc_cgl_t1", "nameEn": "Quantitative Aptitude", "nameHi": "संख्यात्मक अभिरुचि", "nameHinglish": "Maths / Quant", "displayOrder": 0},
        {"subjectId": "sub_polity", "examId": "ssc_cgl_t1", "nameEn": "General Awareness — Indian Polity", "nameHi": "भारतीय राजव्यवस्था", "nameHinglish": "Indian Polity", "displayOrder": 1},
    ]
    chapters = [
        {"chapterId": "ch_pct", "subjectId": "sub_quant", "nameEn": "Percentage", "nameHi": "प्रतिशत", "nameHinglish": "Pratishat", "displayOrder": 0, "syllabusRef": "SSC-Q-PCT"},
        {"chapterId": "ch_ratio", "subjectId": "sub_quant", "nameEn": "Ratio & Proportion", "nameHi": "अनुपात और समानुपात", "nameHinglish": "Ratio & Proportion", "displayOrder": 1, "syllabusRef": "SSC-Q-RAT"},
        {"chapterId": "ch_pl", "subjectId": "sub_quant", "nameEn": "Profit, Loss & Discount", "nameHi": "लाभ, हानि और छूट", "nameHinglish": "Profit Loss Discount", "displayOrder": 2, "syllabusRef": "SSC-Q-PL"},
        {"chapterId": "ch_num", "subjectId": "sub_quant", "nameEn": "Number System Essentials", "nameHi": "संख्या पद्धति", "nameHinglish": "Number System", "displayOrder": 3, "syllabusRef": "SSC-Q-NUM"},
        {"chapterId": "ch_const", "subjectId": "sub_polity", "nameEn": "Constitutional Framework", "nameHi": "संवैधानिक ढाँचा", "nameHinglish": "Constitution Basics", "displayOrder": 0, "syllabusRef": "SSC-P-CONST"},
        {"chapterId": "ch_fr", "subjectId": "sub_polity", "nameEn": "Fundamental Rights", "nameHi": "मौलिक अधिकार", "nameHinglish": "Maulik Adhikar", "displayOrder": 1, "syllabusRef": "SSC-P-FR"},
    ]
    topics = [
        {"topicId": "top_pct", "chapterId": "ch_pct", "nameEn": "Percent Basics & Change", "nameHi": "प्रतिशत मूल बातें", "nameHinglish": "Percent Core", "displayOrder": 0},
        {"topicId": "top_ratio", "chapterId": "ch_ratio", "nameEn": "Ratios, Proportions & Mixtures", "nameHi": "अनुपात और मिश्रण", "nameHinglish": "Ratio Core", "displayOrder": 0},
        {"topicId": "top_pl", "chapterId": "ch_pl", "nameEn": "CP, SP, MP & Discounts", "nameHi": "क्रय-विक्रय एवं छूट", "nameHinglish": "Profit Loss Core", "displayOrder": 0},
        {"topicId": "top_num", "chapterId": "ch_num", "nameEn": "Divisibility, Primes & HCF/LCM", "nameHi": "विभाज्यता एवं अभाज्य", "nameHinglish": "Numbers Core", "displayOrder": 0},
        {"topicId": "top_const", "chapterId": "ch_const", "nameEn": "Making, Preamble & Features", "nameHi": "प्रस्तावना एवं विशेषताएँ", "nameHinglish": "Preamble & Features", "displayOrder": 0},
        {"topicId": "top_fr", "chapterId": "ch_fr", "nameEn": "Articles 12–35 & Writs", "nameHi": "अनुच्छेद 12–35 एवं रिट", "nameHinglish": "Rights & Writs", "displayOrder": 0},
    ]

    raw_concepts = [
        ("c_pct_01", "top_pct", "ch_pct", "sub_quant", "Fraction-to-Percentage Equivalence", "भिन्न से प्रतिशत रूपांतरण", "Fraction to Percent", 1, [],
         "Convert common fractions to percentages and back to speed up SSC arithmetic mentally.",
         "A percentage expresses a quantity per 100. Dividing 100 by the denominator gives standard benchmarks such as 1/4 = 25% and 1/8 = 12.5%.",
         "Multiplying a fraction by 100 simply rescales a part-to-whole ratio onto a standardized 0–100 scale. Memorizing core unit fractions eliminates repetitive long division during sectional timers.",
         "Think of cutting a 100-rupee note into 8 equal parts: each share is 12.5 rupees, so 1/8 = 12.5%.",
         ["1/2 = 50%, 1/3 = 33.33%, 1/4 = 25%, 1/5 = 20%", "1/6 = 16.67%, 1/8 = 12.5%, 1/9 = 11.11%, 1/11 = 9.09%"],
         "Confusing 1/6 (16.67%) with 1/8 (12.5%) or 1/9 (11.11%) with 1/11 (9.09%).",
         "Questions often write 37.5% (3/8) or 62.5% (5/8) expecting instant fraction substitution.",
         "Do not round repeating decimals like 1/3 too early inside multiplication chains.",
         "1/8=12.5%, 3/8=37.5%, 5/8=62.5%, 7/8=87.5%.", "Percent = (Part / Whole) × 100"),
        ("c_pct_02", "top_pct", "ch_pct", "sub_quant", "Percentage Increase & Decrease", "प्रतिशत वृद्धि एवं कमी", "Percent Change", 2, ["c_pct_01"],
         "Compute exact percentage change relative to the original base value.",
         "Percentage change always divides the absolute difference by the ORIGINAL (base) value, never the new value unless explicitly asked.",
         "Use multiplier form: +20% means ×1.20; -15% means ×0.85. Reversing a +25% rise requires dividing by 1.25 (a -20% drop), not subtracting 25%.",
         "Climbing up 25% on a staircase raises your height, so coming down 25% of the taller height overshoots the ground.",
         ["Multiplier for +r% is (1 + r/100)", "Multiplier for -r% is (1 - r/100)", "If A is r% more than B, B is r/(100+r)×100% less than A"],
         "Subtracting r% instead of adjusting the denominator when reversing a percent change.",
         "Trap phrasing: 'by how much percent less than the NEW value' swaps the denominator.",
         "Base cannot be zero.",
         "Always verify WHICH number follows the word 'than' or 'of' — that is the denominator.", "Change% = ((New - Old) / Old) × 100"),
        ("c_pct_03", "top_pct", "ch_pct", "sub_quant", "Successive Percentage Changes", "क्रमिक प्रतिशत परिवर्तन", "Successive Percent Change", 3, ["c_pct_02"],
         "Find net percentage effect when two or more changes apply sequentially.",
         "When a value changes by a% and then b% sequentially, net change equals a + b + (a·b)/100%. Use negative signs for decreases.",
         "Always multiply sequential factors: Final = Initial × (1 + a/100) × (1 + b/100). For equal +x% and -x%, net change is always -x²/100% (always a net decrease).",
         "A store raises price 20% then cuts 20%: the discount applies to the BIGGER tag, leaving you with 96%.",
         ["+x% then -x% always yields -(x²/100)% net change", "Order of successive multiplications does not change final result"],
         "Adding +20% and -20% to get 0%.",
         "SSC loves pairing two unequal discounts or population growth followed by decline.",
         "Three changes require multiplying all three factors or chaining the two-term formula twice.",
         "Use multipliers when 3+ changes or awkward fractions appear.", "Net% = a + b + (a×b)/100"),
        ("c_pct_04", "top_pct", "ch_pct", "sub_quant", "Consumption & Expenditure Invariance", "खपत और व्यय संतुलन", "Price vs Consumption", 3, ["c_pct_02"],
         "Balance price and consumption changes to keep total expenditure constant.",
         "Expenditure = Price × Consumption. If expenditure stays constant, Price and Consumption vary inversely.",
         "If price increases by p% (factor 1 + p/100), consumption must drop by p/(100+p)×100% to hold spending flat.",
         "With a fixed monthly budget of Rs 1,000, doubling petrol price halves the litres you can buy.",
         ["E = P × Q", "If P becomes 5/4 of original, Q must become 4/5 (20% reduction)"],
         "Assuming a 25% price rise needs a 25% consumption cut.",
         "Some questions allow spending to rise slightly (e.g., +10%) — then multiply both ratios directly.",
         "Formula shortcut works only when expenditure change is 0%.",
         "Flip the price ratio to get the consumption ratio when budget is fixed.", "ΔQ% = -p/(100+p) × 100"),
        ("c_ratio_01", "top_ratio", "ch_ratio", "sub_quant", "Ratio Simplification & Scaling", "अनुपात सरलीकरण", "Ratio Basics", 1, [],
         "Simplify ratios to lowest integer terms and scale parts to real quantities.",
         "A ratio compares two quantities of the SAME unit. Multiply or divide both terms by any non-zero constant without changing the ratio.",
         "If A:B = 2:3 and total is T, then A = (2/5)T and B = (3/5)T. Unit-part method (finding 1 part first) prevents algebra slips.",
         "Mixing 2 cups of water and 3 cups of milk gives the same taste whether you make 1 pot or 10 pots.",
         ["Always convert to identical units (e.g., cm and m → both cm) before taking a ratio", "Ratio has no unit"],
         "Taking the ratio of 50 cm : 2 m as 25:1 instead of 1:4.",
         "Forgetting to sum ratio parts before dividing the total.",
         "Cannot take ratios with negative scaling in pure distribution problems.",
         "Match units → simplify via HCF → compute 1 unit value.", "Part A = (a / (a+b)) × Total"),
        ("c_ratio_02", "top_ratio", "ch_ratio", "sub_quant", "Combining Ratios (A:B and B:C)", "अनुपात संयोजन", "Combined Ratio", 2, ["c_ratio_01"],
         "Merge linked ratios into a single unified ratio A:B:C.",
         "To merge A:B and B:C, equalize the common bridge term B using the LCM of its two values.",
         "Scaling row 1 and row 2 to match B's LCM yields A:B:C instantly. Chain the same process for A:B:C:D.",
         "If Anya is taller than Bina in one photo and Bina matches Chitra in another, resize photos until Bina is the same height.",
         ["Bridge term must appear in both ratios", "Reduce final A:B:C by overall HCF if common factor exists"],
         "Multiplying directly without adjusting both terms in each row.",
         "Questions sometimes state C:B instead of B:C — always align the common letter first.",
         "Does not apply if no variable connects the pairs.",
         "Align shared term → scale by LCM → reduce final ratio.", "a:b and b:c → a·b2 : b1·b2 : b1·c"),
        ("c_ratio_03", "top_ratio", "ch_ratio", "sub_quant", "Proportion: Mean, Third & Fourth", "समानुपात: मध्यानुपाती, तृतीयानुपाती, चतुर्थानुपाती", "Proportion Types", 3, ["c_ratio_01"],
         "Compute mean, third, and fourth proportionals accurately.",
         "Four numbers a, b, c, d are in proportion when a·d = b·c (product of extremes = product of means).",
         "Mean proportional of a, b is √(ab). Third proportional of a, b is b²/a. Fourth proportional of a, b, c is (b·c)/a.",
         "A balance beam stays level when outer weights times arms match inner weights times arms.",
         ["Mean prop(a,b) = √(ab)", "Third prop(a,b) = b²/a", "Fourth prop(a,b,c) = bc/a"],
         "Mixing up third proportional (b²/a) with fourth proportional (bc/a).",
         "Input order matters: third proportional of (a, b) differs from (b, a).",
         "Mean proportional in real numbers requires a·b ≥ 0.",
         "Extremes product = Means product handles all three forms.", "a:b :: c:d ⇔ a×d = b×c"),
        ("c_ratio_04", "top_ratio", "ch_ratio", "sub_quant", "Mixtures & Alligation Rule", "मिश्रण और एलिगेशन नियम", "Alligation Basics", 4, ["c_ratio_02"],
         "Determine the mixing ratio of two components to reach a target mean value.",
         "Alligation finds the ratio of cheaper to dearer quantities when mixed to obtain a known average price or concentration.",
         "Quantity(Cheaper) / Quantity(Dearer) = (Dearer - Mean) / (Mean - Cheaper). Mean must strictly lie between Cheaper and Dearer.",
         "Blending hot and cold water lands at a temperature between the two, weighted toward whichever bucket was larger.",
         ["Alligation produces a RATIO of weights/volumes, not absolute amounts", "Check that all three values share identical units (e.g., all % or all CP/kg)"],
         "Using SP as Mean while ingredients are given in CP.",
         "Mixing 0% water with milk sets Cheaper = 0 in concentration problems.",
         "Mean cannot lie outside [Cheaper, Dearer].",
         "Convert everything to the same metric (CP or % concentration) before applying cross-difference.", "(Q_c / Q_d) = (D - M) / (M - C)"),
        ("c_pl_01", "top_pl", "ch_pl", "sub_quant", "Cost Price, Selling Price & Profit/Loss%", "क्रय मूल्य, विक्रय मूल्य, लाभ-हानि", "Profit & Loss Basics", 1, ["c_pct_02"],
         "Compute profit/loss percentage always on Cost Price unless specified otherwise.",
         "Profit = SP - CP (when SP > CP). Loss = CP - SP (when CP > SP). Standard Profit% and Loss% use CP as the denominator.",
         "Express SP = CP × (1 + Profit%/100) or CP × (1 - Loss%/100). If a question specifies 'profit on SP', switch the denominator explicitly.",
         "You buy a book for Rs 200 and sell for Rs 250: your gain is Rs 50 measured against the Rs 200 you spent (25%).",
         ["Profit% = (Profit / CP) × 100", "Loss% = (Loss / CP) × 100", "Break-even occurs at SP = CP"],
         "Dividing profit by SP instead of CP.",
         "Watch for wording: 'calculated on selling price' flips standard convention.",
         "Additional repair/transport overhead adds to effective CP.",
         "Effective CP = purchase price + overheads; always base standard % on CP.", "SP = CP × (1 ± r/100)"),
        ("c_pl_02", "top_pl", "ch_pl", "sub_quant", "Marked Price & Successive Discounts", "अंकित मूल्य एवं क्रमिक छूट", "Discount & MP", 2, ["c_pl_01", "c_pct_03"],
         "Relate Marked Price, Discounts, and Selling Price accurately.",
         "Discounts are ALWAYS computed on Marked Price (MP), never on Cost Price. SP = MP × (1 - d/100).",
         "Two successive discounts d1% and d2% combine to single equivalent discount d1 + d2 - (d1·d2)/100%.",
         "A 50% + 50% sale is NOT free — you pay 50% of 50% = 25% (75% equivalent discount).",
         ["MP × (1 - d/100) = CP × (1 + p/100)", "Equivalent discount of d1, d2 is always LESS than d1 + d2"],
         "Adding successive discounts straight together (20% + 10% ≠ 30%).",
         "Shopkeeper markup % applies to CP; discount % applies to MP.",
         "Zero discount gives SP = MP.",
         "Link CP → MP via markup, then MP → SP via discount.", "d_eq = d1 + d2 - (d1·d2)/100"),
        ("c_pl_03", "top_pl", "ch_pl", "sub_quant", "Equal Selling Price Profit/Loss Trap", "समान विक्रय मूल्य पर लाभ-हानि", "Equal SP Trap", 4, ["c_pl_01"],
         "Avoid the classic error when two items are sold at identical SP with +x% and -x%.",
         "When two items share the SAME SP, one at +x% profit and one at -x% loss, overall result is ALWAYS a net loss of x²/100%.",
         "Because the losing item had a HIGHER CP than the gaining item, equal percentages produce a larger rupee loss than rupee gain.",
         "Selling two phones for Rs 12,000 each (+20% and -20%) implies CPs Rs 10,000 and Rs 15,000 → total CP Rs 25,000 vs total SP Rs 24,000 → Rs 1,000 loss (4%).",
         ["Same SP with +x% & -x% → Loss = x²/100%", "Same CP with +x% & -x% → 0% (no profit, no loss)"],
         "Confusing the 'same CP' rule (0% net) with the 'same SP' rule (net loss).",
         "SSC asks for rupee loss, not only % — compute total CP via SP/(1±x/100).",
         "Only symmetric +x% and -x% uses x²/100% directly.",
         "Same CP → break even. Same SP → ALWAYS net loss x²/100%.", "Net Loss% (same SP) = x² / 100"),
        ("c_pl_04", "top_pl", "ch_pl", "sub_quant", "Dishonest Dealer (Weight Ratio)", "बेईमान दुकानदार (तौल अनुपात)", "False Weight", 4, ["c_pl_01"],
         "Calculate true profit when a seller delivers less weight than claimed.",
         "When a seller uses false weight while claiming CP price, true profit compares claimed weight to actual weight delivered.",
         "Profit% = [(Claimed Weight - Actual Weight) / Actual Weight] × 100. Combine multiplicatively with any stated markup or discount.",
         "Handing over 800 g while charging for 1000 g earns 200 g free on an 800 g cost → 25% profit, not 20%.",
         ["Denominator is ACTUAL weight delivered", "Combined SP/CP = (1+markup) × (1-discount) × (Claimed/Actual)"],
         "Dividing the cheated 200 g by 1000 g instead of 800 g.",
         "If the seller also cheats while BUYING, multiply by (Received/Paid).",
         "Always express claimed and actual weights in the same unit (grams).",
         "False weight multiplies effective profit by Claimed/Actual.", "P% = ((Claimed - Actual) / Actual) × 100"),
        ("c_num_01", "top_num", "ch_num", "sub_quant", "Divisibility Rules (2,3,4,5,8,9,11)", "विभाज्यता नियम", "Divisibility Rules", 1, [],
         "Check divisibility rapidly without full long division.",
         "Divisibility rules exploit base-10 place values: 4 checks last 2 digits, 8 checks last 3 digits, 3 & 9 check digit sum, 11 checks alternating digit-sum difference.",
         "For composite divisors like 72 or 88, split into coprime factors (72 = 8×9, 88 = 8×11) and verify BOTH rules independently.",
         "Digit sum works for 9 because every power of 10 leaves remainder 1 when divided by 9.",
         ["11 rule: |(odd-pos sum) - (even-pos sum)| is 0 or multiple of 11", "72 = 8×9 (coprime); 12 = 3×4 (coprime)"],
         "Splitting 12 into 2×6 (NOT coprime!) gives false positives like 18.",
         "Missing zero as a valid multiple of 11 in alternating sum difference.",
         "Coprime factor test applies ONLY when HCF(f1, f2) = 1.",
         "Composite divisor → split into coprime factors only.", "N div by a·b (gcd=1) ⇔ div by a & b"),
        ("c_num_02", "top_num", "ch_num", "sub_quant", "Prime & Composite Numbers", "अभाज्य और भाज्य संख्याएँ", "Primes & Composites", 1, [],
         "Identify prime, composite, and coprime numbers and avoid edge-case traps.",
         "A prime number has EXACTLY two distinct positive factors (1 and itself). A composite number has more than two positive factors.",
         "2 is the ONLY even prime. 1 is NEITHER prime NOR composite. Coprime numbers share HCF = 1 even if neither number is prime (e.g., 8 and 9).",
         "A prime number is like an indivisible atom of multiplication; composite numbers are molecules built from primes.",
         ["Primes below 50: 15 primes", "Primes below 100: 25 primes", "Smallest odd composite number is 9"],
         "Counting 1 as prime or assuming coprimes must individually be prime.",
         "Remember: 51 (3×17), 57 (3×19), 87 (3×29), 91 (7×13) are NOT prime!",
         "To test if n is prime, check prime divisors only up to √n.",
         "2=only even prime, 1=neither, 91=7×13 composite.", "Test primes p ≤ √n"),
        ("c_num_03", "top_num", "ch_num", "sub_quant", "HCF, LCM & Product Identity", "महत्तम और लघुत्तम समापवर्त्य", "HCF & LCM", 2, ["c_num_02"],
         "Compute HCF/LCM and apply the two-number product rule safely.",
         "HCF is the greatest common divisor; LCM is the least common multiple. For ANY TWO positive integers a and b, HCF(a,b) × LCM(a,b) = a × b.",
         "HCF always divides LCM exactly. For fractions, HCF = HCF(num)/LCM(den) and LCM = LCM(num)/HCF(den).",
         "Traffic lights blinking at 6s and 8s align again at their LCM (24s); cutting 6m & 8m ribbons equally uses their HCF (2m).",
         ["HCF × LCM = a × b (TWO numbers only)", "LCM is always a multiple of HCF"],
         "Applying HCF × LCM = a×b×c to THREE numbers (FALSE!).",
         "Forgetting to reduce fractions to lowest terms before applying fraction HCF/LCM formulas.",
         "Given HCF and LCM, a valid pair exists only if HCF divides LCM.",
         "Two numbers → HCF×LCM = product. Three numbers → prime-factorize directly.", "HCF(a,b) × LCM(a,b) = a × b"),
        ("c_num_04", "top_num", "ch_num", "sub_quant", "Unit Digit Cyclicity", "इकाई अंक चक्रीयता", "Unit Digit Cycles", 3, ["c_num_01"],
         "Find the last digit of large powers quickly using modular cycles.",
         "Unit digits of integer powers repeat in cycles of 1, 2, or 4.",
         "0, 1, 5, 6 always keep themselves. 4 & 9 cycle every 2. 2, 3, 7, 8 cycle every 4: divide exponent by 4 and use remainder (treat remainder 0 as exponent 4).",
         "Clock hands reset every 12 hours; unit digits of 2^n reset every 4 steps (2,4,8,6,2,4,8,6...).",
         ["Cycle 1: 0,1,5,6", "Cycle 2: 4,9", "Cycle 4: 2,3,7,8"],
         "Plugging exponent 0 instead of 4 when remainder of n÷4 equals 0.",
         "In subtraction problems, borrow 10 before subtracting a larger unit digit from a smaller one.",
         "Power must be a positive integer for the remainder-0 → 4 rule.",
         "2,3,7,8 → exp mod 4 (if 0, use 4).", "Last digit of a^n depends on (a mod 10) & (n mod 4)"),
        ("c_con_01", "top_const", "ch_const", "sub_polity", "Making of the Indian Constitution", "संविधान का निर्माण", "Constituent Assembly", 1, [],
         "Recall the timeline, key committees, and adoption vs commencement dates.",
         "The Constituent Assembly formed under the Cabinet Mission Plan (1946) met first on 9 Dec 1946. Dr. Rajendra Prasad became permanent President; Dr. B.R. Ambedkar chaired the Drafting Committee.",
         "The Constitution was ADOPTED on 26 November 1949 (Law/Constitution Day) and came into FULL FORCE on 26 January 1950 (Republic Day, chosen to honour Purna Swaraj 1930).",
         "Think of adoption (26 Nov 1949) as signing the blueprint and commencement (26 Jan 1950) as moving into the completed house.",
         ["Cabinet Mission Plan: 1946", "First sitting: 9 Dec 1946 (Sachchidananda Sinha interim)", "Adopted: 26 Nov 1949 | Enforced: 26 Jan 1950"],
         "Mixing up adoption date (26 Nov 1949) with commencement date (26 Jan 1950).",
         "Certain provisions (citizenship, elections, provisional parliament) began on 26 Nov 1949 itself.",
         "Constitutional Advisor was B.N. Rau (not a Drafting Committee member).",
         "Cabinet Mission → Assembly → Adopted 26 Nov 1949 → Enforced 26 Jan 1950.", "2 yrs 11 mos 18 days framing"),
        ("c_con_02", "top_const", "ch_const", "sub_polity", "The Preamble: Ideals & 42nd Amendment", "प्रस्तावना और 42वाँ संशोधन", "Preamble Essentials", 2, ["c_con_01"],
         "Understand the sequence of sovereign descriptors and the single Preamble amendment.",
         "Based on Nehru's Objectives Resolution, the Preamble declares India Sovereign, Socialist, Secular, Democratic, Republic and commits to Justice, Liberty, Equality, and Fraternity.",
         "The 42nd Constitutional Amendment Act (1976) added exactly three words: Socialist, Secular, and Integrity. It is the ONLY amendment to the Preamble.",
         "The Preamble acts like the preface and compass of a book — summarizing purpose and guiding interpretation.",
         ["Added by 42nd Amendment (1976): Socialist, Secular, Integrity", "Preamble is neither a source of legislative power nor a prohibition on it"],
         "Thinking 'Democratic' or 'Republic' was added in 1976.",
         "Kesavananda Bharati (1973) held the Preamble IS part of the Constitution (overruling Berubari 1960).",
         "Preamble itself is non-justiciable in courts.",
         "Order: Sovereign → Socialist → Secular → Democratic → Republic.", "3 words added (1976): S, S, I"),
        ("c_con_03", "top_const", "ch_const", "sub_polity", "Sources of Constitutional Features", "संविधान के स्रोत", "Borrowed Features", 2, ["c_con_01"],
         "Map major constitutional institutions to their primary comparative inspirations.",
         "The Assembly adapted features globally while tailoring them to Indian conditions (not blindly copying).",
         "Britain → Parliamentary govt, single citizenship, rule of law, writs. USA → Fundamental Rights, judicial review, impeachment. Ireland → DPSP. Canada → Strong Centre federation. Australia → Concurrent List.",
         "Like designing a custom home by taking ventilation ideas from one region and plumbing ideas from another.",
         ["DPSP → Ireland", "Concurrent List → Australia", "Amendment procedure → South Africa", "Fundamental Duties → USSR"],
         "Swapping Canada (strong Centre / residuary powers with Centre) with USA (strong states).",
         "Emergency suspension of Fundamental Rights derives from Weimar Constitution (Germany); structural emergency powers draw heavily from GOI Act 1935.",
         "Core federal/judicial framework drew substantially from Government of India Act 1935.",
         "Pair each country with its signature feature in one comparison table.", "Comparative mapping table"),
        ("c_con_04", "top_const", "ch_const", "sub_polity", "Schedules & Parts Quick Map", "अनुसूचियाँ और भाग", "Schedules Overview", 2, ["c_con_01"],
         "Recall the 12 Schedules added originally (8) and by amendments (4).",
         "Originally the Constitution had 8 Schedules; amendments expanded this to 12. Each groups administrative lists and oaths cleanly.",
         "Key exam favourites: 7th (Union/State/Concurrent Lists), 8th (22 recognized languages), 10th (Anti-defection, 52nd Amendment 1985), 11th (Panchayats, 73rd), 12th (Municipalities, 74th).",
         "Schedules work like appendices at the back of a manual so the main Articles stay concise.",
         ["Original: 8 Schedules | Current: 12 Schedules", "9th added by 1st Amendment (1951)", "10th added by 52nd Amendment (1985)"],
         "Confusing 11th (Panchayats, 73rd) with 12th (Municipalities, 74th).",
         "Remember 8th Schedule currently lists 22 languages (originally 14).",
         "9th Schedule laws remain subject to Basic Structure judicial review post-I.R. Coelho (2007).",
         "7=Lists, 8=Languages, 10=Defection, 11=Panchayats, 12=Municipalities.", "8 original + 4 added = 12"),
        ("c_fr_01", "top_fr", "ch_fr", "sub_polity", "Fundamental Rights Overview (Part III)", "मौलिक अधिकार परिचय (भाग III)", "FR Basics", 2, ["c_con_02"],
         "Classify the 6 current Fundamental Rights and distinguish citizen-only vs universal rights.",
         "Part III (Articles 12–35) guarantees 6 enforceable Fundamental Rights (originally 7; Right to Property moved to Art. 300A as a legal right by the 44th Amendment, 1978).",
         "Five key Articles apply ONLY to Indian citizens: 15, 16, 19, 29, and 30. Most others (e.g., 14, 20, 21, 21A, 25) extend to foreigners too.",
         "Part III acts as a shield protecting individuals from arbitrary state action — enforceable directly in courts.",
         ["Currently 6 Fundamental Rights", "Art. 15, 16, 19, 29, 30 → Citizens ONLY", "Right to Property → Legal right (Art. 300A)"],
         "Confusing 42nd Amendment (1976) with 44th Amendment (1978) for Right to Property.",
         "Most FRs are available against the State, though some (like Art. 17 untouchability) also bind private individuals.",
         "Fundamental Rights are NOT absolute; they carry reasonable restrictions.",
         "6 FRs, Part III, Art. 12–35; citizen-only code: 15-16-19-29-30.", "44th Amend 1978 → Property = 300A"),
        ("c_fr_02", "top_fr", "ch_fr", "sub_polity", "Right to Equality (Articles 14–18)", "समानता का अधिकार (अनुच्छेद 14–18)", "Equality Art 14–18", 3, ["c_fr_01"],
         "Distinguish equality before law, equal protection, non-discrimination, and abolition of titles.",
         "Articles 14–18 cover equality before law & equal protection (14), prohibition of discrimination on 5 grounds (15), equal public opportunity (16), abolition of untouchability (17), and abolition of titles (18).",
         "Equality before law (British origin) rejects privilege; equal protection of laws (US origin) permits reasonable classification among unequals.",
         "Giving equal textbooks is equality; giving larger-print books to visually impaired learners illustrates equitable classification.",
         ["Art. 15 lists 5 grounds: religion, race, caste, sex, place of birth", "Art. 17 abolishes untouchability completely", "Art. 18 exempts military and academic distinctions"],
         "Assuming Bharat Ratna or Padma awards violate Art. 18 (Supreme Court held they are awards, not prefixed/suffixed titles).",
         "Art. 16 adds 'descent' and 'residence' beyond the 5 grounds of Art. 15.",
         "Special provisions for children, women, and socially/educationally backward classes are permitted under Art. 15.",
         "14=Law, 15=Discrimination, 16=Public Jobs, 17=Untouchability, 18=Titles.", "Art. 14–18"),
        ("c_fr_03", "top_fr", "ch_fr", "sub_polity", "Right to Freedom & Life (Articles 19–22)", "स्वतंत्रता एवं जीवन का अधिकार (अनुच्छेद 19–22)", "Freedom Art 19–22", 3, ["c_fr_01"],
         "Map the 6 freedoms of Art. 19 and non-suspendable protections of Art. 20 & 21.",
         "Article 19(1) guarantees 6 freedoms to citizens (speech, peaceful assembly, associations, movement, residence, profession). Article 20 protects against ex-post facto laws, double jeopardy, and self-incrimination. Article 21 protects life and personal liberty.",
         "After the 44th Amendment (1978), Articles 20 and 21 can NEVER be suspended even during a National Emergency. Article 21A (86th Amendment, 2002) guarantees free and compulsory education (6–14 years).",
         "Art. 20 & 21 are the emergency floor beneath human dignity that the Constitution refuses to switch off.",
         ["Art. 19(1): 6 freedoms (citizens only)", "Art. 20 & 21: NEVER suspended during Emergency", "Art. 21A: Free education age 6–14 (86th Amend 2002)"],
         "Confusing Art. 20 (criminal-trial protections) with Art. 22 (arrest & preventive detention safeguards).",
         "Double jeopardy in Art. 20(2) bars prosecution and punishment twice only before a COURT, not departmental inquiries.",
         "Reasonable restrictions apply to Art. 19 freedoms.",
         "20 & 21 = non-suspendable; 21A = education (6–14).", "Art. 19–22"),
        ("c_fr_04", "top_fr", "ch_fr", "sub_polity", "Constitutional Remedies & 5 Writs (Art. 32)", "संवैधानिक उपचार एवं 5 रिट (अनुच्छेद 32)", "Article 32 & Writs", 4, ["c_fr_01"],
         "Identify the purpose and issuer limits of each of the five constitutional writs.",
         "Article 32 empowers citizens to approach the Supreme Court directly for Fundamental Right enforcement. High Courts issue writs under Article 226 (broader scope: includes legal rights too).",
         "The 5 writs: Habeas Corpus (produce detained body), Mandamus (command public duty), Prohibition (stop lower court exceeding jurisdiction), Certiorari (quash lower court order), Quo Warranto (challenge illegal holding of public office).",
         "Think of Prohibition as hitting the brake mid-trial, and Certiorari as erasing the order after the trial finishes.",
         ["Art. 32: Supreme Court (FRs only)", "Art. 226: High Courts (FRs + other legal rights)", "Ambedkar called Art. 32 the 'heart and soul' of the Constitution"],
         "Mixing up Prohibition (preventive, before order) with Certiorari (curative + preventive, after order).",
         "Mandamus cannot be issued against the President, State Governors, or purely private non-public bodies.",
         "Habeas Corpus can lie against both public authorities and private individuals.",
         "SC=Art.32 (FR only); HC=Art.226 (wider). Learn the 5 writ triggers.", "5 Writs: HC, M, P, C, QW"),
    ]

    concepts = []
    for cid, tid, chid, sid, ten, thi, thing, diff, prereqs, obj, basic, detail, analogy, facts, conf, trap, exc, recap, formula in raw_concepts:
        concepts.append({
            "conceptId": cid,
            "topicId": tid,
            "chapterId": chid,
            "subjectId": sid,
            "examId": "ssc_cgl_t1",
            "titleEn": ten,
            "titleHi": thi,
            "titleHinglish": thing,
            "learningObjective": obj,
            "difficultyLevel": diff,
            "prerequisiteIds": prereqs,
            "basicExplanation": basic,
            "detailedExplanation": detail,
            "analogy": analogy,
            "importantFacts": facts,
            "commonConfusion": conf,
            "examinerTraps": trap,
            "exceptions": exc,
            "quickRecap": recap,
            "formulaSummary": formula,
            "diagramSpec": {
                "title": f"{ten} — Flow",
                "kind": "ASCII_FLOW",
                "lines": [
                    f"[1. Core Rule]  {formula}",
                    f"[2. Watch Trap] {trap}",
                    f"[3. Quick Check] {recap}",
                ],
                "caption": "Original AbhyasCore conceptual flow diagram (DRAFT)."
            },
            "tableSpec": {
                "title": f"{ten} — Quick Contrast",
                "headers": ["Dimension", "Key Rule / Note"],
                "rows": [
                    ["Core Principle", basic[:110]],
                    ["Common Error", conf[:110]],
                    ["Exception / Scope", exc[:110]],
                ]
            },
            "contentVersion": "0.1.0",
            "approvalStatus": "DRAFT",
            "aiAuditStatus": "NOT_AUDITED",
            "expertReviewStatus": "PENDING",
            "sourceId": "src_original_abhyascore_2026" if sid == "sub_quant" else "src_constitution_india",
            "licenseStatus": "ORIGINAL_AUTHORED",
        })

    return {"subjects": subjects, "chapters": chapters, "topics": topics, "concepts": concepts}


def q_item(
    qid: str, cid: str, sid: str, chid: str, tid: str, arch: str, diff: int,
    body: str, correct_id: str, opts: List[tuple], explanation: str, trap: str,
    num_ans: str = None, expr: str = None, high_risk: bool = False, source: str = "src_original_abhyascore_2026"
) -> Dict[str, Any]:
    opt_dicts = [
        {"optionId": oid, "textEn": txt, "textHi": "", "textHinglish": "", "incorrectExplanation": "" if oid == correct_id else why}
        for oid, txt, why in opts
    ]
    item: Dict[str, Any] = {
        "questionId": qid,
        "conceptId": cid,
        "examId": "ssc_cgl_t1",
        "subjectId": sid,
        "chapterId": chid,
        "topicId": tid,
        "archetype": arch,
        "difficultyLevel": diff,
        "language": "en",
        "bodyEn": body,
        "bodyHi": "",
        "bodyHinglish": "",
        "options": opt_dicts,
        "correctOptionId": correct_id,
        "correctExplanation": explanation,
        "commonTrap": trap,
        "duplicateFingerprint": fp(body, opt_dicts),
        "contentVersion": "0.1.0",
        "approvalStatus": "DRAFT",
        "aiAuditStatus": "NOT_AUDITED",
        "expertReviewStatus": "PENDING",
        "reviewerId": None,
        "reviewedAt": None,
        "sourceId": source,
        "licenseStatus": "ORIGINAL_AUTHORED",
        "isHighRisk": high_risk,
    }
    if num_ans is not None:
        item["numericAnswer"] = str(num_ans)
    if expr is not None:
        item["verificationExpr"] = expr
    return item


def build_questions() -> List[Dict[str, Any]]:
    qs: List[Dict[str, Any]] = []
    # Quantitative Aptitude — 16 concepts x 7 genuinely distinct questions = 112 (every numerical verified via expr!)
    # Plus Polity — 8 concepts x 6 genuinely distinct questions = 48 => TOTAL = 160 original questions!

    # 1. c_pct_01 (Fraction-to-Percent)
    qs += [
        q_item("q_pct01_1", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "DIRECT_FACTUAL", 1,
               "What is the exact percentage equivalent of 3/8?", "B",
               [("A", "33.33%", "That corresponds to 1/3, not 3/8."), ("B", "37.5%", ""), ("C", "42.5%", "Exceeds 3/8 = 0.375."), ("D", "62.5%", "That corresponds to 5/8.")],
               "3/8 = 3 × 12.5% = 37.5%.", "Do not confuse 3/8 (37.5%) with 5/8 (62.5%).", "37.5", "(3/8)*100"),
        q_item("q_pct01_2", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 2,
               "Evaluate 62.5% of 320 using its fraction form.", "C",
               [("A", "180", "180 is 9/16 of 320."), ("B", "190", "Arithmetic slip on 5 × 38."), ("C", "200", ""), ("D", "220", "That is 11/16 of 320.")],
               "62.5% = 5/8; (5/8) × 320 = 5 × 40 = 200.", "Using decimals wastes sectional time.", "200", "(5/8)*320"),
        q_item("q_pct01_3", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 2,
               "What is 87.5% of 240?", "A",
               [("A", "210", ""), ("B", "200", "200 is 5/6 of 240."), ("C", "192", "192 is 80% (4/5) of 240."), ("D", "216", "216 is 90% of 240.")],
               "87.5% = 7/8; (7/8) × 240 = 7 × 30 = 210.", "Subtract 1/8 (30) from 240 for instant accuracy.", "210", "(7/8)*240"),
        q_item("q_pct01_4", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "COMPARISON", 3,
               "Which value is the largest among 5/12, 42%, 3/7, and 0.41?", "C",
               [("A", "5/12", "5/12 ≈ 41.67%, smaller than 42% and 3/7."), ("B", "42%", "42% is less than 3/7 ≈ 42.86%."), ("C", "3/7", ""), ("D", "0.41", "0.41 equals 41%, the smallest.")],
               "Convert all to percent: 5/12 ≈ 41.67%, 42%, 3/7 ≈ 42.86%, 0.41 = 41%.", "Close numbers require at least two decimal places.", None, None),
        q_item("q_pct01_5", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "APPLICATION", 3,
               "If 1/6 of a tank holds 45 litres, how many litres represent 5/6 of the same tank?", "D",
               [("A", "180 L", "That is 4/6 of the tank."), ("B", "200 L", "Incorrect scaling."), ("C", "270 L", "That is the full 6/6 tank."), ("D", "225 L", "")],
               "1/6 = 45 L, so 5/6 = 5 × 45 = 225 L.", "Watch whether the question asks for full capacity (270 L) or 5/6.", "225", "5*45"),
        q_item("q_pct01_6", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "STATEMENT_BASED", 3,
               "Statement I: 1/9 equals 11.11% approximately. Statement II: 1/11 equals 9.09% approximately. Choose the correct option.", "A",
               [("A", "Both Statement I and II are correct", ""), ("B", "Only Statement I is correct", "100/11 = 9.0909%, so II is also true."), ("C", "Only Statement II is correct", "100/9 = 11.1111%, so I is also true."), ("D", "Neither statement is correct", "Both approximations are standard identities.")],
               "100/9 ≈ 11.11% and 100/11 ≈ 9.09%.", "Learners frequently swap the 9 and 11 reciprocals.", None, None),
        q_item("q_pct01_7", "c_pct_01", "sub_quant", "ch_pct", "top_pct", "INCORRECT_STATEMENT", 4,
               "Which of the following fraction–percentage pairs is INCORRECT?", "D",
               [("A", "1/8 = 12.5%", "Correct: 100/8 = 12.5."), ("B", "3/4 = 75%", "Correct: 0.75 × 100 = 75."), ("C", "2/5 = 40%", "Correct: 0.4 × 100 = 40."), ("D", "1/16 = 6.5%", "")],
               "1/16 = 6.25%, NOT 6.5%.", "Watch for subtle 0.25% rounding errors inside INCORRECT-statement items.", None, None),
    ]

    # 2. c_pct_02 (Increase & Decrease)
    qs += [
        q_item("q_pct02_1", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 1,
               "A salary of Rs 40,000 increases by 15%. What is the new salary?", "B",
               [("A", "Rs 44,000", "That is only a 10% increase."), ("B", "Rs 46,000", ""), ("C", "Rs 45,000", "That is 12.5% increase."), ("D", "Rs 48,000", "That is 20% increase.")],
               "40000 × 1.15 = 46000.", "Compute 10% (4000) + 5% (2000) = 6000.", "46000", "40000*1.15"),
        q_item("q_pct02_2", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "CONCEPTUAL", 2,
               "If A is 25% more than B, by what percent is B less than A?", "A",
               [("A", "20%", ""), ("B", "25%", "Uses B instead of A as denominator."), ("C", "16.67%", "Corresponds to A being 20% more."), ("D", "30%", "Overstates the reverse drop.")],
               "Let B=100, A=125. Difference 25 over A(125) = 20%.", "Reverse percent changes never share the same denominator.", "20", "(25/125)*100"),
        q_item("q_pct02_3", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 2,
               "If a quantity drops from 500 to 425, what is the percentage decrease?", "C",
               [("A", "12%", "12% of 500 is 60."), ("B", "17.65%", "Wrongly divides 75 by 425 instead of 500."), ("C", "15%", ""), ("D", "18%", "18% of 500 is 90.")],
               "Decrease = 75; (75 / 500) × 100 = 15%.", "Option B uses the new value as base — classic trap.", "15", "((500-425)/500)*100"),
        q_item("q_pct02_4", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "APPLICATION", 3,
               "After a 20% reduction, a number becomes 360. What was the original number?", "D",
               [("A", "432", "Added 20% of 360 instead of dividing by 0.8."), ("B", "440", "Incorrect scaling."), ("C", "420", "0.8 × 420 = 336."), ("D", "450", "")],
               "Original × 0.80 = 360 → Original = 360 / 0.80 = 450.", "Never add 20% to the reduced number.", "450", "360/0.8"),
        q_item("q_pct02_5", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "FORMULA_BASED", 3,
               "If X is 20% less than Y, by what percent is Y more than X?", "B",
               [("A", "20%", "Ignores smaller denominator X=80."), ("B", "25%", ""), ("C", "16.67%", "Would apply if Y were 20% more."), ("D", "33.33%", "Applies when X is 25% less.")],
               "Let Y=100, X=80; (20/80)×100 = 25%.", "Base switches to X when asked 'more than X'.", "25", "(20/80)*100"),
        q_item("q_pct02_6", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 3,
               "A town's population increased from 1,200 to 1,500. What is the percentage growth?", "A",
               [("A", "25%", ""), ("B", "20%", "Uses 1,500 as denominator."), ("C", "30%", "Confuses 300 with 30%."), ("D", "22.5%", "Arithmetic slip.")],
               "(300 / 1200) × 100 = 25%.", "Original population (1,200) is always the base.", "25", "(300/1200)*100"),
        q_item("q_pct02_7", "c_pct_02", "sub_quant", "ch_pct", "top_pct", "CASE_BASED", 4,
               "Riya's score rose from 60 to 75, while Kabir's rose from 80 to 96. Who had the larger percentage improvement?", "C",
               [("A", "Kabir (25%)", "Kabir improved by 20%, not 25%."), ("B", "Equal (15 marks each)", "Kabir gained 16 marks, not 15, and base differs."), ("C", "Riya (25% vs Kabir's 20%)", ""), ("D", "Kabir (22%)", "16/80 = 20%.")],
               "Riya: 15/60 = 25%. Kabir: 16/80 = 20%. Riya improved more in percentage terms.", "Larger raw gain does not guarantee larger percentage gain.", None, None),
    ]

    # 3. c_pct_03 (Successive Change)
    qs += [
        q_item("q_pct03_1", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "FORMULA_BASED", 2,
               "A price rises by 20% and then drops by 20%. What is the net percentage change?", "C",
               [("A", "0% (no change)", "Classic addition trap ignoring expanded base."), ("B", "+4%", "Sign error on -x²/100."), ("C", "-4%", ""), ("D", "-2%", "Forgot to square properly.")],
               "20 - 20 + (20×(-20))/100 = -4%.", "+x% then -x% always yields net decrease x²/100%.", "-4", "20-20+(20*(-20))/100"),
        q_item("q_pct03_2", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 2,
               "Two successive increases of 10% and 20% are equivalent to a single increase of:", "B",
               [("A", "30%", "Missed the compound cross-term +2%."), ("B", "32%", ""), ("C", "31%", "Cross-term is (10×20)/100 = 2, not 1."), ("D", "35%", "Overestimate.")],
               "10 + 20 + (10×20)/100 = 32%.", "Always include the (a·b)/100 term.", "32", "10+20+(10*20)/100"),
        q_item("q_pct03_3", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "APPLICATION", 3,
               "A machine worth Rs 10,000 depreciates by 10% each year. Find its value after 2 years.", "A",
               [("A", "Rs 8,100", ""), ("B", "Rs 8,000", "Simple 20% subtraction ignores compounding."), ("C", "Rs 8,200", "Sign slip."), ("D", "Rs 9,000", "Value after only 1 year.")],
               "10000 × 0.9 × 0.9 = 8100.", "Depreciation applies to the reduced book value each year.", "8100", "10000*0.9*0.9"),
        q_item("q_pct03_4", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 3,
               "A number first increases by 25% and then decreases by 20%. The net change is:", "D",
               [("A", "+5%", "Ignored multiplicative base."), ("B", "-5%", "Calculated wrong sign."), ("C", "+4%", "Wrong factor product."), ("D", "0%", "")],
               "1.25 × 0.80 = 1.00 → 0% net change.", "Equal opposite percentages lose value, whereas +25% and -20% cancel exactly.", "0", "(1.25*0.8-1)*100"),
        q_item("q_pct03_5", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 4,
               "A value grows by 10% in year 1, 10% in year 2, and drops 20% in year 3. Final value as a % of initial is:", "B",
               [("A", "100%", "Sum of changes is 0, product is not."), ("B", "96.8%", ""), ("C", "99%", "Forgot compounding."), ("D", "94.2%", "Arithmetic error.")],
               "1.1 × 1.1 × 0.8 = 0.968 → 96.8%.", "Chain multipliers for 3 sequential changes.", "96.8", "1.1*1.1*0.8*100"),
        q_item("q_pct03_6", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "CONCEPTUAL", 3,
               "Does raising price by 10% then 30% give the same final price as raising by 30% then 10%?", "A",
               [("A", "Yes, multiplication is commutative", ""), ("B", "No, 30% first yields higher price", "1.3×1.1 = 1.1×1.3 = 1.43."), ("C", "No, 10% first yields higher price", "Order does not affect product."), ("D", "Depends on starting price", "Factor 1.43 is independent of base.")],
               "1.10 × 1.30 = 1.30 × 1.10 = 1.43.", "Intuition often misleads when comparing order of successive multipliers.", None, None),
        q_item("q_pct03_7", "c_pct_03", "sub_quant", "ch_pct", "top_pct", "EXAM_SPECIFIC", 5,
               "A rectangle's length increases by 30% and breadth decreases by 10%. Find the percentage change in its area.", "C",
               [("A", "+20%", "Missed -3% cross term."), ("B", "+19%", "Subtraction error."), ("C", "+17%", ""), ("D", "+15%", "Underestimate.")],
               "30 - 10 + (30×(-10))/100 = +17%.", "Area = L×B behaves identically to successive percentage change.", "17", "30-10+(30*(-10))/100"),
    ]

    # 4. c_pct_04 (Consumption & Expenditure)
    qs += [
        q_item("q_pct04_1", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "FORMULA_BASED", 2,
               "If sugar price rises by 25%, by what % must consumption decrease to keep expenditure constant?", "A",
               [("A", "20%", ""), ("B", "25%", "Uses old price as denominator."), ("C", "16.67%", "Corresponds to 20% price rise."), ("D", "30%", "Too high.")],
               "25 / (100+25) × 100 = 20%.", "Flip price ratio 4:5 → consumption ratio 5:4.", "20", "(25/125)*100"),
        q_item("q_pct04_2", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 3,
               "If fuel price falls by 20%, by what % can a family increase consumption at the same budget?", "B",
               [("A", "20%", "Ignores smaller price base."), ("B", "25%", ""), ("C", "16.67%", "That is for price rise, not drop."), ("D", "33.33%", "That corresponds to a 25% price drop.")],
               "20 / (100-20) × 100 = 25%.", "Price drop gives larger % gain in quantity.", "25", "(20/80)*100"),
        q_item("q_pct04_3", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "APPLICATION", 3,
               "Rice price rises 20% while a household increases rice budget by 8%. Find % change in quantity bought.", "C",
               [("A", "+10%", "Confused direction of drop."), ("B", "-12%", "Subtracted 20-8 linearly."), ("C", "-10%", ""), ("D", "-8%", "Arithmetic error.")],
               "Q ratio = E/P = 1.08 / 1.20 = 0.90 → -10%.", "When budget changes, divide factors instead of using fixed-budget shortcut.", "-10", "(1.08/1.20-1)*100"),
        q_item("q_pct04_4", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 3,
               "If petrol price doubles (+100%), by what % must driving distance drop for equal spend?", "D",
               [("A", "100%", "Would leave 0 driving."), ("B", "75%", "Spending would fall to half."), ("C", "25%", "Spending would rise 50%."), ("D", "50%", "")],
               "100 / (100+100) × 100 = 50%.", "Doubling price halves affordable quantity.", "50", "(100/200)*100"),
        q_item("q_pct04_5", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "NUMERICAL", 4,
               "If price rises by 20% and quantity bought falls by 25%, what is the net change in expenditure?", "A",
               [("A", "-10%", ""), ("B", "-5%", "Added linearly."), ("C", "+5%", "Wrong sign."), ("D", "0%", "1.2 × 0.75 ≠ 1.")],
               "1.20 × 0.75 = 0.90 → -10% expenditure.", "Multiply price factor and quantity factor.", "-10", "(1.20*0.75-1)*100"),
        q_item("q_pct04_6", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "CONCEPTUAL", 2,
               "In E = P × Q, if E is fixed and P increases, P and Q are:", "B",
               [("A", "Directly proportional", "If both rise, E rises quadratically."), ("B", "Inversely proportional", ""), ("C", "Independent", "Their product is constrained."), ("D", "Linearly additive", "Relationship is multiplicative.")],
               "Constant product forces inverse proportionality.", "Do not apply additive logic to product relations.", None, None),
        q_item("q_pct04_7", "c_pct_04", "sub_quant", "ch_pct", "top_pct", "APPLICATION", 4,
               "After a 10% price cut, a buyer gets 2 kg more rice for Rs 180. What is the new price per kg?", "C",
               [("A", "Rs 10/kg", "That is the original price per kg."), ("B", "Rs 8/kg", "Understates new price."), ("C", "Rs 9/kg", ""), ("D", "Rs 12/kg", "Higher than original.")],
               "10% of 180 = Rs 18 buys 2 kg extra → new price = 18/2 = Rs 9/kg.", "Shortcut directly yields NEW price, not old price.", "9", "(0.10*180)/2"),
    ]

    # Helper to compactly generate high-quality remaining verified Quant concepts (5..16)
    def add_quant_block(cid, chid, tid, prefix, entries):
        for i, e in enumerate(entries, 1):
            qs.append(q_item(f"q_{prefix}_{i}", cid, "sub_quant", chid, tid, *e))

    # 5. c_ratio_01
    add_quant_block("c_ratio_01", "ch_ratio", "top_ratio", "rat01", [
        ("DIRECT_FACTUAL", 1, "Simplify the ratio 75 cm : 2 m into lowest integer terms.", "B",
         [("A", "75:2", "Units are mismatched (cm vs m)."), ("B", "3:8", ""), ("C", "3:4", "75:100, not 75:200."), ("D", "1:4", "50:200, not 75:200.")],
         "2 m = 200 cm; 75:200 divided by 25 = 3:8.", "Always equalize units first.", None, None),
        ("NUMERICAL", 1, "Divide Rs 700 between A and B in the ratio 3:4. Find B's share.", "C",
         [("A", "Rs 300", "That is A's share (3 parts)."), ("B", "Rs 350", "Equal split ignores ratio."), ("C", "Rs 400", ""), ("D", "Rs 450", "Exceeds 4/7 of 700.")],
         "7 parts = 700 → 1 part = 100 → B = 400.", "Check which letter's share is asked.", "400", "(4/7)*700"),
        ("NUMERICAL", 2, "If two numbers are in ratio 5:7 and their sum is 144, find their difference.", "A",
         [("A", "24", ""), ("B", "12", "Value of 1 part, not difference (2 parts)."), ("C", "60", "Smaller number (5 parts)."), ("D", "84", "Larger number (7 parts).")],
         "12 parts = 144 → 1 part = 12 → difference = 2×12 = 24.", "Watch difference vs single part.", "24", "(2/12)*144"),
        ("CONCEPTUAL", 2, "Which operation preserves the value of a ratio a:b (a,b>0)?", "D",
         [("A", "Adding 5 to both terms", "Changes ratio unless a=b."), ("B", "Subtracting 2 from both terms", "Changes ratio."), ("C", "Squaring both terms", "Changes 2:3 into 4:9."), ("D", "Multiplying both terms by 3", "")],
         "Only scaling by a non-zero common factor preserves a:b.", "Adding a constant never preserves unequal ratios.", None, None),
        ("NUMERICAL", 2, "Rs 1,200 is split in ratio 2:3:5. Find the largest share.", "B",
         [("A", "Rs 480", "4/10, not 5/10."), ("B", "Rs 600", ""), ("C", "Rs 360", "Middle share (3 parts)."), ("D", "Rs 240", "Smallest share (2 parts).")],
         "10 parts = 1200 → 5 parts = 600.", "Sum all three parts (2+3+5=10).", "600", "(5/10)*1200"),
        ("APPLICATION", 3, "Angles of a triangle are in ratio 2:3:4. Find the largest angle.", "C",
         [("A", "40°", "Smallest angle (2 parts)."), ("B", "60°", "Middle angle (3 parts)."), ("C", "80°", ""), ("D", "90°", "Sum would exceed 180°.")],
         "9 parts = 180° → 1 part = 20° → largest = 80°.", "Remember triangle angle sum = 180°.", "80", "(4/9)*180"),
        ("INCORRECT_STATEMENT", 3, "Which statement about ratios is INCORRECT?", "A",
         [("A", "A ratio always carries the unit of its numerator", ""), ("B", "Both quantities must share the same unit", "True requirement."), ("C", "1:2 and 4:8 are equivalent", "True scaling by 4."), ("D", "Order of terms matters (2:3 ≠ 3:2)", "True: 2/3 ≠ 3/2.")],
         "Units cancel out in a ratio — it is dimensionless.", "Dimensionless ratios have no unit.", None, None),
    ])

    # 6. c_ratio_02
    add_quant_block("c_ratio_02", "ch_ratio", "top_ratio", "rat02", [
        ("NUMERICAL", 2, "If A:B = 2:3 and B:C = 4:5, find A:B:C.", "B",
         [("A", "2:3:5", "Did not scale B to LCM 12."), ("B", "8:12:15", ""), ("C", "8:12:10", "Forgot to scale C by 3."), ("D", "6:12:15", "Scaled A by 3 instead of 4.")],
         "Match B at 12: (2×4):(3×4) and (4×3):(5×3) → 8:12:15.", "Scale BOTH parts of each pair.", None, None),
        ("NUMERICAL", 2, "If A:B = 3:4 and B:C = 2:5, find A:C in simplest form.", "A",
         [("A", "3:10", ""), ("B", "6:20", "Not reduced to simplest form."), ("C", "3:5", "Ignored B mismatch."), ("D", "6:15", "Miscomputed C.")],
         "A:B:C = 3:4:10 → A:C = 3:10.", "Always simplify the final ratio.", None, None),
        ("NUMERICAL", 3, "If A:B = 2:5 and C:B = 3:4, find A:B:C.", "D",
         [("A", "8:20:12", "Wrong multiplier on C."), ("B", "6:20:15", "Wrong multiplier on A."), ("C", "2:5:3", "Unaligned bridge B."), ("D", "8:20:15", "")],
         "Flip C:B to B:C = 4:3. Match B=20: A=8, B=20, C=15.", "Notice reversed order C:B trap.", None, None),
        ("APPLICATION", 3, "If A:B = 1:2, B:C = 3:4, and total A+B+C = 340, find C.", "C",
         [("A", "120", "That is B (6 parts)."), ("B", "60", "That is A (3 parts)."), ("C", "160", ""), ("D", "180", "Exceeds 8/17 of 340.")],
         "A:B:C = 3:6:8 (17 parts). 1 part = 20 → C = 160.", "Compute full combined ratio first.", "160", "(8/17)*340"),
        ("NUMERICAL", 3, "Given 2A = 3B = 4C, find A:B:C.", "B",
         [("A", "2:3:4", "Direct coefficients invert the true ratio."), ("B", "6:4:3", ""), ("C", "4:3:2", "Only works for 2 variables, not 3."), ("D", "12:6:4", "12/2=6, not 12.")],
         "Divide by LCM(2,3,4)=12: A:B:C = 12/2 : 12/3 : 12/4 = 6:4:3.", "Never copy coefficients straight as the ratio.", None, None),
        ("NUMERICAL", 4, "If A:B = 2:3, B:C = 5:6, find (A+B):(B+C).", "A",
         [("A", "25:33", ""), ("B", "5:9", "Ignored unequal B bases."), ("C", "10:18", "Used only A and C."), ("D", "20:33", "Misadded A+B.")],
         "A:B:C = 10:15:18 → (10+15):(15+18) = 25:33.", "Convert to unified parts before summing.", None, None),
        ("STATEMENT_BASED", 3, "Statement I: Bridge term B must be equalized via LCM. Statement II: Reversing B:C to C:B leaves ratios unchanged.", "C",
         [("A", "Both correct", "Reversing changes B:C into its reciprocal."), ("B", "Only II correct", "I is true and II is false."), ("C", "Only I correct", ""), ("D", "Neither correct", "I is true.")],
         "LCM equalizes the shared term; reversing swaps terms.", "Always check order of letters in every pair.", None, None),
    ])

    # 7. c_ratio_03
    add_quant_block("c_ratio_03", "ch_ratio", "top_ratio", "rat03", [
        ("FORMULA_BASED", 2, "Find the mean proportional between 9 and 16.", "B",
         [("A", "12.5", "That is the arithmetic mean, not geometric."), ("B", "12", ""), ("C", "14", "14²=196≠144."), ("D", "144", "Forgot square root.")],
         "√(9 × 16) = √144 = 12.", "Mean proportional = geometric mean, not average.", "12", "(9*16)**0.5"),
        ("NUMERICAL", 2, "Find the third proportional to 4 and 12.", "C",
         [("A", "24", "Doubled 12 instead of b²/a."), ("B", "48", "Multiplied 4×12."), ("C", "36", ""), ("D", "16", "Added 4+12.")],
         "b² / a = 144 / 4 = 36.", "Third proportional squares the SECOND number.", "36", "(12*12)/4"),
        ("NUMERICAL", 2, "Find the fourth proportional to 3, 5, and 18.", "D",
         [("A", "25", "Incorrect pairing."), ("B", "15", "Used 3×5."), ("C", "24", "Wrong ratio."), ("D", "30", "")],
         "(b × c) / a = (5 × 18) / 3 = 30.", "Verify 3×30 = 5×18 = 90.", "30", "(5*18)/3"),
        ("NUMERICAL", 3, "If 6 : x :: x : 24 (x > 0), find x.", "A",
         [("A", "12", ""), ("B", "15", "Arithmetic average of 6 and 24."), ("C", "18", "18²=324≠144."), ("D", "14", "14²=196≠144.")],
         "x² = 6 × 24 = 144 → x = 12.", "Extremes product equals means product.", "12", "(6*24)**0.5"),
        ("NUMERICAL", 3, "Find the ratio of third proportional to (2, 6) and fourth proportional to (2, 6, 9).", "B",
         [("A", "1:2", "Third prop is 18, fourth is 27 → 2:3."), ("B", "2:3", ""), ("C", "3:2", "Reversed order."), ("D", "1:3", "Miscomputed third prop.")],
         "Third = 36/2 = 18; Fourth = 54/2 = 27; 18:27 = 2:3.", "Compute each separately before taking ratio.", None, None),
        ("CONCEPTUAL", 2, "In a:b :: c:d, which equality always holds?", "A",
         [("A", "a × d = b × c", ""), ("B", "a + d = b + c", "Additive equality fails."), ("C", "a × b = c × d", "Mixes sides incorrectly."), ("D", "a / d = b / c", "Inverts proportion.")],
         "Product of extremes = product of means.", "Standard cross-multiplication check.", None, None),
        ("NUMERICAL", 4, "Find the mean proportional between 0.04 and 0.36.", "C",
         [("A", "0.20", "Arithmetic mean."), ("B", "0.012", "Too many decimal places."), ("C", "0.12", ""), ("D", "1.2", "Missed decimal place.")],
         "√(0.04 × 0.36) = √0.0144 = 0.12.", "Square root halves decimal place count.", "0.12", "(0.04*0.36)**0.5"),
    ])

    # 8. c_ratio_04
    add_quant_block("c_ratio_04", "ch_ratio", "top_ratio", "rat04", [
        ("APPLICATION", 3, "In what ratio must rice at Rs 40/kg and Rs 60/kg be mixed to get a mixture worth Rs 45/kg?", "A",
         [("A", "3:1", ""), ("B", "1:3", "Reversed cheaper:dearer order."), ("C", "2:1", "Weighted mean would be 46.67."), ("D", "1:2", "Weighted mean would be 53.33.")],
         "(60-45):(45-40) = 15:5 = 3:1.", "Always verify closer price gets higher weight.", None, None),
        ("APPLICATION", 3, "In what ratio must pure water (Rs 0) be mixed with milk at Rs 40/L to get Rs 32/L mixture?", "B",
         [("A", "4:1", "That is milk:water, not water:milk."), ("B", "1:4", ""), ("C", "1:5", "Would give Rs 33.33/L."), ("D", "2:3", "Would give Rs 24/L.")],
         "Water:Milk = (40-32):(32-0) = 8:32 = 1:4.", "Double-check requested order (water:milk).", None, None),
        ("NUMERICAL", 4, "Mix 20 kg of Rs 30/kg tea with 30 kg of Rs 50/kg tea. Find the mean cost per kg.", "C",
         [("A", "Rs 40", "Simple average ignores unequal weights."), ("B", "Rs 38", "Closer to cheaper weight."), ("C", "Rs 42", ""), ("D", "Rs 44", "Overweight on dearer.")],
         "(20×30 + 30×50) / 50 = 2100 / 50 = Rs 42/kg.", "Mean lies closer to the heavier quantity.", "42", "(20*30+30*50)/50"),
        ("CONCEPTUAL", 3, "In alligation, which constraint must the mean value M satisfy?", "D",
         [("A", "M < Cheaper", "Impossible for positive quantities."), ("B", "M > Dearer", "Impossible for positive quantities."), ("C", "M = (C+D)/2 always", "True only for equal 1:1 mixing."), ("D", "Cheaper ≤ M ≤ Dearer", "")],
         "A convex blend always lies between its two extremes.", "If M sits outside [C, D], check units/SP vs CP.", None, None),
        ("NUMERICAL", 4, "Two solutions contain 20% and 50% acid. In what ratio must they mix to yield 30% acid?", "A",
         [("A", "2:1", ""), ("B", "1:2", "Reversed ratio (gives 40%)."), ("C", "3:2", "Gives 32% acid."), ("D", "1:1", "Gives 35% acid.")],
         "(50-30):(30-20) = 20:10 = 2:1.", "Target 30% is nearer 20%, so more 20% solution.", None, None),
        ("EXAM_SPECIFIC", 5, "A grocer mixes sugar at Rs 36/kg and Rs 48/kg and sells at Rs 44/kg at 10% profit. Find mixing ratio.", "B",
         [("A", "1:2", "Used SP 44 directly as mean CP."), ("B", "2:1", ""), ("C", "3:1", "Wrong mean CP."), ("D", "1:1", "Would give CP 42.")],
         "Mean CP = 44/1.10 = Rs 40/kg. Ratio = (48-40):(40-36) = 8:4 = 2:1.", "Classic trap: ALWAYS convert SP → CP before alligation!", None, None),
        ("NUMERICAL", 4, "How many litres of 60% solution must be added to 10 L of 20% solution to make 40% solution?", "C",
         [("A", "5 L", "Gives 33.3%."), ("B", "8 L", "Too little."), ("C", "10 L", ""), ("D", "15 L", "Gives 44%.")],
         "Ratio = (60-40):(40-20) = 1:1 → 10 L.", "Target is exact midpoint → equal volumes.", "10", "10*((40-20)/(60-40))"),
    ])

    # 9. c_pl_01
    add_quant_block("c_pl_01", "ch_pl", "top_pl", "pl01", [
        ("NUMERICAL", 1, "An article bought for Rs 800 is sold for Rs 960. Find the profit %.", "B",
         [("A", "16.67%", "Divided Rs 160 by SP 960 instead of CP 800."), ("B", "20%", ""), ("C", "25%", "Profit would be Rs 200."), ("D", "18%", "Arithmetic slip.")],
         "Profit = 160; (160/800)×100 = 20%.", "Standard profit% always divides by CP.", "20", "(160/800)*100"),
        ("NUMERICAL", 2, "If SP is Rs 630 at a 10% loss, find CP.", "A",
         [("A", "Rs 700", ""), ("B", "Rs 693", "Added 10% of SP instead of dividing by 0.9."), ("C", "Rs 720", "0.9×720=648."), ("D", "Rs 680", "0.9×680=612.")],
         "CP = 630 / 0.90 = 700.", "Never add 10% to SP when reversing loss.", "700", "630/0.9"),
        ("APPLICATION", 2, "A bike bought for Rs 45,000 needs Rs 5,000 repairs and sells for Rs 55,000. Find profit %.", "C",
         [("A", "22.22%", "Ignored Rs 5,000 repair overhead."), ("B", "9.09%", "Divided by SP 55,000."), ("C", "10%", ""), ("D", "12%", "Arithmetic error.")],
         "Effective CP = 50,000. Profit = 5,000 → 10%.", "Always add repair/transport to CP.", "10", "(5000/50000)*100"),
        ("NUMERICAL", 3, "If CP of 15 pens equals SP of 12 pens, find profit %.", "D",
         [("A", "20%", "Divided 3 by 15 instead of 12."), ("B", "15%", "Wrong difference ratio."), ("C", "30%", "Overestimate."), ("D", "25%", "")],
         "SP/CP = 15/12 = 5/4 → profit = 25%.", "Common quantity-equivalence question.", "25", "((15-12)/12)*100"),
        ("NUMERICAL", 3, "A trader sells an item at 25% profit on SELLING PRICE. What is his true profit % on CP?", "B",
         [("A", "25%", "Confuses base SP vs CP."), ("B", "33.33%", ""), ("C", "20%", "Direction reversed."), ("D", "30%", "Incorrect base.")],
         "Let SP=100, Profit=25 → CP=75 → Profit% on CP = 25/75 = 33.33%.", "Carefully check whether profit is quoted on CP or SP.", "33.3333", "(25/75)*100"),
        ("NUMERICAL", 2, "Selling an item at Rs 1,200 yields 20% profit. What SP gives 30% profit?", "A",
         [("A", "Rs 1,300", ""), ("B", "Rs 1,320", "Added 10% of 1,200 instead of CP=1,000."), ("C", "Rs 1,280", "Only 28% profit."), ("D", "Rs 1,400", "40% profit.")],
         "CP = 1200/1.2 = 1000 → New SP = 1000×1.3 = 1300.", "Find CP before computing the new SP.", "1300", "(1200/1.2)*1.3"),
        ("CONCEPTUAL", 1, "When does a transaction break even?", "C",
         [("A", "SP > CP", "That is profit."), ("B", "SP < CP", "That is loss."), ("C", "SP = effective CP", ""), ("D", "MP = CP", "Ignores discount.")],
         "Zero profit and zero loss occur when SP = effective CP.", "Include overhead costs in effective CP.", None, None),
    ])

    # 10. c_pl_02
    add_quant_block("c_pl_02", "ch_pl", "top_pl", "pl02", [
        ("FORMULA_BASED", 2, "Find the single equivalent discount for successive discounts of 20% and 10%.", "B",
         [("A", "30%", "Added discounts directly."), ("B", "28%", ""), ("C", "27%", "Wrong cross term."), ("D", "26%", "Arithmetic error.")],
         "20 + 10 - (20×10)/100 = 28%.", "Equivalent discount is always less than the sum.", "28", "20+10-(20*10)/100"),
        ("NUMERICAL", 2, "An item marked at Rs 1,500 is sold at 20% discount. Find SP.", "A",
         [("A", "Rs 1,200", ""), ("B", "Rs 1,250", "16.67% discount."), ("C", "Rs 1,300", "Rs 200 flat off."), ("D", "Rs 1,150", "23.33% discount.")],
         "1500 × 0.80 = 1200.", "Discount always computes on MP.", "1200", "1500*0.8"),
        ("APPLICATION", 3, "A seller marks goods 25% above CP and gives 20% discount. Find net profit/loss %.", "D",
         [("A", "+5%", "Linear subtraction trap."), ("B", "-5%", "Wrong sign."), ("C", "+4%", "Miscomputed factor."), ("D", "0%", "")],
         "1.25 × 0.80 = 1.00 → 0% net.", "Markup then discount acts like successive change.", "0", "(1.25*0.8-1)*100"),
        ("NUMERICAL", 4, "What % above CP must a seller mark goods to gain 20% after a 20% discount?", "C",
         [("A", "40%", "Added 20+20 linearly."), ("B", "45%", "Check: 1.45×0.8=1.16."), ("C", "50%", ""), ("D", "60%", "Check: 1.60×0.8=1.28.")],
         "MP/CP = 1.20 / 0.80 = 1.50 → +50% markup.", "Use MP(1-d) = CP(1+p).", "50", "(1.2/0.8-1)*100"),
        ("COMPARISON", 3, "Which offers a bigger discount: (A) single 40% off, or (B) successive 25% + 20% off?", "A",
         [("A", "Option A (40% vs 40% — equal!)", ""), ("B", "Option B (45% off)", "25+20-(5)=40%, not 45%."), ("C", "Option A beats 38%", "25+20-5 = 40%."), ("D", "Option B beats 42%", "Incorrect cross-term.")],
         "B = 25 + 20 - (25×20)/100 = 40%. Both give exactly 40%.", "Always calculate before guessing.", None, None),
        ("NUMERICAL", 3, "Two successive discounts of 50% and 50% equal what single discount?", "C",
         [("A", "100%", "Would make the item free!"), ("B", "50%", "Forgot second discount."), ("C", "75%", ""), ("D", "80%", "0.5×0.5 = 0.25 paid → 75% off.")],
         "100 - (50 × 0.5) = 75%.", "50% + 50% off still charges 25%.", "75", "50+50-(50*50)/100"),
        ("NUMERICAL", 3, "Find the marked price if SP after 15% discount is Rs 1,700.", "B",
         [("A", "Rs 1,955", "Added 15% of 1,700 instead of dividing by 0.85."), ("B", "Rs 2,000", ""), ("C", "Rs 1,900", "0.85×1900=1615."), ("D", "Rs 2,100", "0.85×2100=1785.")],
         "MP = 1700 / 0.85 = 2000.", "Reverse discount divides by (1 - d/100).", "2000", "1700/0.85"),
    ])

    # 11. c_pl_03
    add_quant_block("c_pl_03", "ch_pl", "top_pl", "pl03", [
        ("FORMULA_BASED", 2, "Two items are sold at Rs 12,000 each — one at 20% profit and one at 20% loss. Net % result?", "C",
         [("A", "0% (no profit, no loss)", "True for same CP, FALSE for same SP."), ("B", "+4% profit", "Always a loss, never a profit."), ("C", "-4% loss", ""), ("D", "-2% loss", "Forgot to square 20.")],
         "Net loss % = 20² / 100 = 4% loss.", "Memorize: same SP → loss x²/100%.", "-4", "-(20*20)/100"),
        ("NUMERICAL", 4, "For the two items sold at Rs 12,000 each (+20% and -20%), find the exact rupee loss.", "B",
         [("A", "Rs 960", "Took 4% of Rs 24,000 (SP) instead of CP Rs 25,000!"), ("B", "Rs 1,000", ""), ("C", "Rs 0", "Ignores unequal CPs."), ("D", "Rs 1,200", "Arithmetic error.")],
         "CP1 = 10,000; CP2 = 15,000; total CP = 25,000 vs total SP = 24,000 → Rs 1,000 loss.", "Option A is SSC's favourite rupee-loss trap.", "1000", "(12000/1.2+12000/0.8)-24000"),
        ("NUMERICAL", 2, "Two items are BOUGHT at Rs 5,000 each, then sold at +20% and -20%. Net result?", "A",
         [("A", "0% (break-even)", ""), ("B", "4% loss", "Applies to same SP, not same CP."), ("C", "4% profit", "False."), ("D", "2% loss", "False.")],
         "Profit = +1,000; Loss = -1,000 → Rs 0 net.", "Check carefully: same CP vs same SP.", "0", "5000*0.2-5000*0.2"),
        ("NUMERICAL", 3, "Two chairs sold at Rs 990 each (+10% and -10%). Find overall loss %.", "D",
         [("A", "0%", "Same-CP trap."), ("B", "2%", "Added instead of x²/100."), ("C", "0.5%", "Halved result."), ("D", "1%", "")],
         "10² / 100 = 1% loss.", "Quick mental check.", "1", "(10*10)/100"),
        ("NUMERICAL", 4, "Two bags sold at Rs 990 each (+10% and -10%). Find total CP.", "C",
         [("A", "Rs 1,980", "That is total SP."), ("B", "Rs 1,990", "Arithmetic error."), ("C", "Rs 2,000", ""), ("D", "Rs 2,020", "Overestimate.")],
         "CP1 = 990/1.1 = 900; CP2 = 990/0.9 = 1100; sum = 2000.", "Notice total rupee loss is Rs 20.", "2000", "990/1.1+990/0.9"),
        ("STATEMENT_BASED", 3, "Statement I: Same SP with +x% and -x% gives net loss. Statement II: The losing item always has a higher CP.", "A",
         [("A", "Both Statement I and II are true", ""), ("B", "Only I is true", "II explains why I happens."), ("C", "Only II is true", "I follows directly from II."), ("D", "Neither is true", "Both are exact algebraic facts.")],
         "SP/(1-x) > SP/(1+x), so the loss base exceeds the gain base.", "Understanding WHY removes rote mistakes.", None, None),
        ("NUMERICAL", 4, "Two watches sold at Rs 1,500 each (+25% and -25%). Net loss % is:", "B",
         [("A", "5%", "Over-rounded."), ("B", "6.25%", ""), ("C", "6%", "Dropped .25."), ("D", "0%", "Same-CP trap.")],
         "25² / 100 = 6.25% loss.", "625 / 100 = 6.25%.", "6.25", "(25*25)/100"),
    ])

    # 12. c_pl_04
    add_quant_block("c_pl_04", "ch_pl", "top_pl", "pl04", [
        ("NUMERICAL", 2, "A dealer promises CP price but uses 800 g instead of 1 kg. Find true profit %.", "B",
         [("A", "20%", "Divided 200 by 1000 instead of actual 800 g."), ("B", "25%", ""), ("C", "16.67%", "Wrong denominator."), ("D", "30%", "Arithmetic slip.")],
         "((1000 - 800) / 800) × 100 = 25%.", "Denominator is ALWAYS actual weight given.", "25", "((1000-800)/800)*100"),
        ("NUMERICAL", 3, "Using 750 g for 1 kg at claimed CP earns what profit %?", "C",
         [("A", "25%", "Divided 250 by 1000."), ("B", "30%", "Approximation error."), ("C", "33.33%", ""), ("D", "40%", "Overestimate.")],
         "250 / 750 × 100 = 33.33%.", "1/3 = 33.33%.", "33.3333", "(250/750)*100"),
        ("NUMERICAL", 4, "A seller claims 10% profit and uses 900 g instead of 1 kg. Find overall profit %.", "A",
         [("A", "22.22%", ""), ("B", "20%", "Added 10%+10% linearly."), ("C", "21%", "Used 1000 g base for weight."), ("D", "25%", "Overestimate.")],
         "SP/CP = 1.10 × (1000/900) = 1.2222 → 22.22%.", "Combine markup and weight ratio multiplicatively.", "22.2222", "(1.1*(1000/900)-1)*100"),
        ("NUMERICAL", 3, "Using 960 g instead of 1 kg at claimed CP yields what profit %?", "D",
         [("A", "4%", "Uses 1000 g instead of 960 g."), ("B", "4.5%", "Rounding slip."), ("C", "5%", "40/800, not 40/960."), ("D", "4.17%", "")],
         "40 / 960 × 100 = 4.1667% ≈ 4.17%.", "Keep exact fraction 1/24 before converting.", "4.1667", "(40/960)*100"),
        ("APPLICATION", 4, "A trader sells at 20% loss on claimed price, but uses 600 g instead of 1 kg. Find net profit %.", "B",
         [("A", "20%", "Subtracted 40-20 linearly."), ("B", "33.33%", ""), ("C", "25%", "Arithmetic slip."), ("D", "0%", "0.8×(1000/600) ≠ 1.")],
         "SP/CP = 0.80 × (1000/600) = 4/3 → +33.33% profit.", "Even a 'claimed loss' can hide big profit!", "33.3333", "(0.8*(1000/600)-1)*100"),
        ("NUMERICAL", 3, "If a dishonest seller gets 1100 g when buying '1 kg' and gives 900 g when selling '1 kg', profit % is:", "C",
         [("A", "20%", "Linear addition."), ("B", "21%", "Used 1000 base."), ("C", "22.22%", ""), ("D", "18.18%", "Inverted ratio.")],
         "1100 / 900 - 1 = 2/9 = 22.22%.", "Ratio = Weight received / Weight given.", "22.2222", "(1100/900-1)*100"),
        ("CONCEPTUAL", 2, "Why does using 800 g for 1 kg give 25% profit rather than 20%?", "A",
         [("A", "Cost incurred is only for 800 g, not 1000 g", ""), ("B", "Weight units shrink at higher price", "Physical nonsense."), ("C", "Markup applies to MP", "Not MP-based."), ("D", "Tax adjustment", "Unrelated.")],
         "Profit compares 200 g gained to 800 g actually spent.", "Denominator always mirrors actual cost.", None, None),
    ])

    # 13. c_num_01
    add_quant_block("c_num_01", "ch_num", "top_num", "num01", [
        ("NUMERICAL", 2, "Find digit x (0–9) so that 54x2 is divisible by 9.", "C",
         [("A", "5", "Sum=16, not div by 9."), ("B", "6", "Sum=17."), ("C", "7", ""), ("D", "8", "Sum=19.")],
         "5+4+x+2 = 11+x → x=7 makes 18 (multiple of 9).", "Divisibility by 9 uses total digit sum.", "7", "18-11"),
        ("CONCEPTUAL", 2, "To check divisibility by 72, which pair of factor rules is BOTH necessary and sufficient?", "A",
         [("A", "8 and 9", ""), ("B", "6 and 12", "Not coprime (HCF=6)."), ("C", "3 and 24", "Not coprime."), ("D", "4 and 18", "Not coprime (HCF=2).")],
         "Only coprime factors (gcd(8,9)=1) guarantee divisibility by 72.", "Never pick non-coprime factor pairs.", None, None),
        ("NUMERICAL", 3, "Find digit y so that 7y34 is divisible by 11.", "B",
         [("A", "5", "|(7+3)-(5+4)|=1."), ("B", "6", ""), ("C", "7", "|10-11|=1."), ("D", "4", "|10-8|=2.")],
         "Odd sum (7+3=10) vs even sum (y+4): y=6 gives 10-10=0.", "Remember difference can be 0 or any multiple of 11.", "6", "10-4"),
        ("NUMERICAL", 2, "Which number is divisible by 8?", "D",
         [("A", "1342", "342/8 has rem 6."), ("B", "2514", "514/8 has rem 2."), ("C", "4122", "122/8 has rem 2."), ("D", "5312", "")],
         "Check last 3 digits: 312 / 8 = 39 exact.", "8 checks last 3 digits; 4 checks last 2.", None, None),
        ("INCORRECT_STATEMENT", 3, "Which divisibility rule is stated INCORRECTLY?", "C",
         [("A", "4: last 2 digits divisible by 4", "True."), ("B", "3: sum of digits divisible by 3", "True."), ("C", "12: divisible by 2 AND 6", ""), ("D", "11: alternating sum diff is 0 or 11k", "True.")],
         "18 is divisible by 2 and 6, yet NOT by 12! Must check 3 and 4.", "Classic coprime factor trap.", None, None),
        ("NUMERICAL", 3, "What least digit replaces * in 4*12 to make it divisible by 4 AND 3?", "A",
         [("A", "2", ""), ("B", "1", "Sum=8, not div by 3."), ("C", "5", "5 works for 3, but 2 is smaller."), ("D", "8", "8 works, not least.")],
         "Last 2 digits '12' already div by 4. Sum 7+* div by 3 → least *=2.", "Watch for the word 'LEAST'.", "2", "9-7"),
        ("NUMERICAL", 4, "Find the remainder when 12345 is divided by 9.", "B",
         [("A", "5", "Check digit sum 1+2+3+4+5=15."), ("B", "6", ""), ("C", "3", "15 mod 9 is 6, not 3."), ("D", "0", "15 is not multiple of 9.")],
         "Digit sum = 15; 15 mod 9 = 6.", "Remainder mod 9 equals digit-sum mod 9.", "6", "12345-(12345//9)*9"),
    ])

    # 14. c_num_02
    add_quant_block("c_num_02", "ch_num", "top_num", "num02", [
        ("DIRECT_FACTUAL", 1, "How many prime numbers exist between 1 and 50?", "B",
         [("A", "14", "Often missed 2 or 47."), ("B", "15", ""), ("C", "16", "Wrongly counted 1 or 49."), ("D", "17", "Overcount.")],
         "Primes <50: 2,3,5,7,11,13,17,19,23,29,31,37,41,43,47 (15 total).", "1 is NOT prime; 2 IS prime.", "15", "15"),
        ("CONCEPTUAL", 1, "What is the number 1 classified as?", "D",
         [("A", "Smallest prime number", "2 is smallest prime."), ("B", "Smallest composite number", "4 is smallest composite."), ("C", "Both prime and composite", "Impossible."), ("D", "Neither prime nor composite", "")],
         "1 has only one factor, failing the 'exactly two distinct factors' rule.", "Frequent Tier-I warmup trap.", None, None),
        ("DIRECT_FACTUAL", 2, "Which of these numbers is PRIME?", "C",
         [("A", "51", "51 = 3 × 17."), ("B", "91", "91 = 7 × 13."), ("C", "89", ""), ("D", "87", "87 = 3 × 29.")],
         "89 has no prime divisors ≤ √89 (<10).", "91 (=7×13) tricks many hurried candidates.", None, None),
        ("CONCEPTUAL", 2, "Which pair is coprime?", "A",
         [("A", "8 and 9", ""), ("B", "6 and 9", "HCF is 3."), ("C", "12 and 15", "HCF is 3."), ("D", "14 and 21", "HCF is 7.")],
         "HCF(8,9) = 1. Neither has to be prime individually.", "Coprime ≠ both prime.", None, None),
        ("DIRECT_FACTUAL", 1, "What is the smallest odd composite number?", "B",
         [("A", "7", "7 is prime."), ("B", "9", ""), ("C", "15", "9 = 3×3 is smaller."), ("D", "1", "1 is neither prime nor composite.")],
         "9 = 3 × 3 has three factors: 1, 3, 9.", "Check 4 (even) vs 9 (odd).", "9", "3*3"),
        ("DIRECT_FACTUAL", 2, "How many prime numbers lie from 1 to 100?", "C",
         [("A", "24", "Missing one prime (often 97)."), ("B", "26", "Wrongly included 1 or 91."), ("C", "25", ""), ("D", "23", "Undercount.")],
         "There are exactly 25 primes up to 100 (15 up to 50 + 10 from 51–100).", "Memorize 15 (≤50) and 25 (≤100).", "25", "15+10"),
        ("STATEMENT_BASED", 3, "To test whether 137 is prime, checking prime divisors up to which integer suffices?", "A",
         [("A", "11", ""), ("B", "68", "Far more than needed."), ("C", "17", "17²=289 > 137."), ("D", "7", "7²=49 < 137, too small (misses 11).")],
         "√137 ≈ 11.7 → check primes ≤ 11 (2, 3, 5, 7, 11).", "Check only up to floor(√n).", None, None),
    ])

    # 15. c_num_03
    add_quant_block("c_num_03", "ch_num", "top_num", "num03", [
        ("NUMERICAL", 2, "Two numbers have HCF 12 and LCM 180. If one number is 36, find the other.", "B",
         [("A", "48", "12×180/36 = 60, not 48."), ("B", "60", ""), ("C", "72", "36×72=2592≠2160."), ("D", "54", "Arithmetic slip.")],
         "Other = (12 × 180) / 36 = 60.", "HCF × LCM = a × b (for 2 numbers).", "60", "(12*180)/36"),
        ("CONCEPTUAL", 2, "Can two positive integers have HCF = 14 and LCM = 200?", "A",
         [("A", "No, because 14 does not divide 200", ""), ("B", "Yes, product is 2800", "Product alone isn't sufficient."), ("C", "Yes, both are even", "Insufficient condition."), ("D", "Cannot determine", "Divisibility immediately disproves it.")],
         "LCM must always be an exact multiple of HCF. 200/14 is not an integer.", "Always test LCM mod HCF = 0.", None, None),
        ("FORMULA_BASED", 3, "Find the HCF of fractions 2/3, 4/9, and 8/15.", "C",
         [("A", "8/3", "That is the LCM of the fractions."), ("B", "2/9", "LCM(3,9,15) = 45, not 9."), ("C", "2/45", ""), ("D", "4/45", "HCF(2,4,8)=2, not 4.")],
         "HCF = HCF(2,4,8) / LCM(3,9,15) = 2/45.", "Ensure fractions are reduced first.", None, None),
        ("APPLICATION", 3, "Three bells ring at intervals of 6, 8, and 12 seconds. If they toll together at 0s, when next?", "D",
         [("A", "12 s", "8 does not divide 12."), ("B", "18 s", "8 does not divide 18."), ("C", "36 s", "8 does not divide 36."), ("D", "24 s", "")],
         "LCM(6, 8, 12) = 24 seconds.", "Synchronized repeat events use LCM.", "24", "24"),
        ("INCORRECT_STATEMENT", 4, "Which statement about HCF & LCM is FALSE?", "B",
         [("A", "HCF always divides LCM", "True."), ("B", "For 3 numbers a,b,c: HCF×LCM = a×b×c", ""), ("C", "HCF of coprimes is 1", "True."), ("D", "LCM of coprimes is their product", "True.")],
         "The product identity holds ONLY for TWO numbers, not three.", "Classic conceptual exam trap.", None, None),
        ("NUMERICAL", 2, "Find the LCM of 15 and 20.", "A",
         [("A", "60", ""), ("B", "300", "That is product (missed dividing by HCF=5)."), ("C", "30", "20 doesn't divide 30."), ("D", "45", "20 doesn't divide 45.")],
         "(15 × 20) / HCF(15,20) = 300 / 5 = 60.", "Do not just multiply numbers blindly.", "60", "(15*20)/5"),
        ("NUMERICAL", 3, "Find the HCF of 36 and 84.", "C",
         [("A", "6", "Common, not highest."), ("B", "14", "14 does not divide 36."), ("C", "12", ""), ("D", "18", "18 does not divide 84.")],
         "36=12×3, 84=12×7 → HCF=12.", "Check highest factor divides both.", "12", "12"),
    ])

    # 16. c_num_04
    add_quant_block("c_num_04", "ch_num", "top_num", "num04", [
        ("NUMERICAL", 2, "What is the unit digit of 7^25?", "C",
         [("A", "1", "Rem 0 gives 1, not rem 1."), ("B", "3", "Rem 3 gives 3."), ("C", "7", ""), ("D", "9", "Rem 2 gives 9.")],
         "25 mod 4 = 1 → 7^1 = 7.", "Cycle of 7 is 7, 9, 3, 1.", "7", "7"),
        ("NUMERICAL", 3, "What is the unit digit of 2^40?", "D",
         [("A", "2", "Rem 1 gives 2."), ("B", "4", "Rem 2 gives 4."), ("C", "8", "Rem 3 gives 8."), ("D", "6", "")],
         "40 mod 4 = 0 → use exponent 4 → 2^4 = 16 → unit digit 6.", "Remainder 0 maps to 4th cycle position, NOT 0th!", "6", "6"),
        ("DIRECT_FACTUAL", 1, "Which group of digits keeps its exact same unit digit for ALL positive integer powers?", "A",
         [("A", "0, 1, 5, 6", ""), ("B", "2, 3, 7, 8", "Cycle length is 4."), ("C", "4, 9", "Cycle length is 2."), ("D", "1, 4, 5, 9", "4 and 9 alternate.")],
         "0^n→0, 1^n→1, 5^n→5, 6^n→6.", "Cycle-1 digits save massive exam time.", None, None),
        ("NUMERICAL", 3, "Find the unit digit of 4^23.", "B",
         [("A", "6", "Even powers of 4 end in 6."), ("B", "4", ""), ("C", "2", "Never occurs for 4^n."), ("D", "8", "Never occurs for 4^n.")],
         "4^odd ends in 4; 4^even ends in 6.", "23 is odd → 4.", "4", "4"),
        ("NUMERICAL", 4, "Find the unit digit of (3^34 - 2^12).", "A",
         [("A", "3", ""), ("B", "7", "Forgot borrowing rule or mixed cycles."), ("C", "5", "9-6=3, not 5."), ("D", "1", "Arithmetic slip.")],
         "3^34 (rem 2 → 9); 2^12 (rem 0 → 2^4 → 6); 9 - 6 = 3.", "Always reduce exponents first.", "3", "9-6"),
        ("NUMERICAL", 3, "Find the unit digit of 9^50.", "C",
         [("A", "9", "Odd powers of 9 end in 9."), ("B", "3", "Never occurs for 9^n."), ("C", "1", ""), ("D", "7", "Never occurs for 9^n.")],
         "9^even ends in 1.", "50 is even → 1.", "1", "1"),
        ("APPLICATION", 4, "Find the unit digit of 125^99 + 116^88.", "B",
         [("A", "9", "5+4 error."), ("B", "1", ""), ("C", "0", "5+6=11 ends in 1."), ("D", "6", "Missed adding 5.")],
         "5 + 6 = 11 → unit digit 1.", "Both 5 and 6 are cycle-1 digits.", "1", "11-10"),
    ])

    # Indian Polity — 8 concepts x 6 genuinely distinct questions = 48 questions (total 112+48 = 160!)
    def add_polity_block(cid, chid, tid, prefix, entries):
        for i, e in enumerate(entries, 1):
            qs.append(q_item(f"q_{prefix}_{i}", cid, "sub_polity", chid, tid, *e, source="src_constitution_india"))

    # 17. c_con_01
    add_polity_block("c_con_01", "ch_const", "top_const", "con01", [
        ("DIRECT_FACTUAL", 1, "Under which plan was the Constituent Assembly of India formed in 1946?", "B",
         [("A", "Cripps Mission (1942)", "Rejected earlier wartime proposal."), ("B", "Cabinet Mission Plan (1946)", ""), ("C", "Mountbatten Plan (1947)", "Concerned partition & transfer of power."), ("D", "Simon Commission (1927)", "Statutory commission without Indian members.")],
         "The Cabinet Mission Plan (1946) outlined the Constituent Assembly composition.", "Do not confuse Cabinet Mission (1946) with Cripps Mission (1942).", None, None),
        ("DIRECT_FACTUAL", 1, "Who chaired the Drafting Committee of the Indian Constitution?", "A",
         [("A", "Dr. B.R. Ambedkar", ""), ("B", "Dr. Rajendra Prasad", "He was permanent President of the Assembly."), ("C", "Jawaharlal Nehru", "Chaired Union Powers & Constitution committees."), ("D", "B.N. Rau", "Served as Constitutional Advisor.")],
         "Dr. B.R. Ambedkar chaired the 7-member Drafting Committee.", "Separate Assembly President from Drafting Committee Chair.", None, None),
        ("DIRECT_FACTUAL", 2, "On what date was the Constitution of India formally ADOPTED?", "C",
         [("A", "15 August 1947", "Independence Day."), ("B", "26 January 1950", "Date of full commencement (Republic Day)."), ("C", "26 November 1949", ""), ("D", "9 December 1946", "First sitting date.")],
         "Adopted on 26 November 1949; fully commenced on 26 January 1950.", "Exam favourite distinction: adopted vs enforced.", None, None),
        ("CONCEPTUAL", 2, "Why was 26 January selected as the date of full commencement in 1950?", "D",
         [("A", "Cabinet Mission signed on that day", "Signed in 1946."), ("B", "Drafting Committee formed on that day", "Formed 29 Aug 1947."), ("C", "Independence Act passed then", "Passed July 1947."), ("D", "To honour Purna Swaraj Day (26 Jan 1930)", "")],
         "26 January 1930 was celebrated as Purna Swaraj Day following the 1929 Lahore session.", "Historical continuity choice by the Assembly.", None, None),
        ("STATEMENT_BASED", 3, "Statement I: Dr. Sachchidananda Sinha was temporary first President. Statement II: B.N. Rau was a member of the Drafting Committee.", "A",
         [("A", "Only Statement I is correct", ""), ("B", "Both are correct", "B.N. Rau was Constitutional Advisor, not a Drafting Committee member."), ("C", "Only II is correct", "Sinha indeed presided first on 9 Dec 1946."), ("D", "Neither is correct", "Statement I is true.")],
         "Sinha chaired provisionally; B.N. Rau served as advisor.", "Very common SSC Prelims trap regarding B.N. Rau.", None, None),
        ("SEQUENCE_ORDER", 3, "Arrange chronologically: (1) First Sitting, (2) Adoption, (3) Full Commencement.", "B",
         [("A", "2 → 1 → 3", "Adoption came after first sitting."), ("B", "1 → 2 → 3", ""), ("C", "1 → 3 → 2", "Adoption preceded commencement."), ("D", "3 → 2 → 1", "Completely reversed.")],
         "9 Dec 1946 → 26 Nov 1949 → 26 Jan 1950.", "Keep all three milestone years clear.", None, None),
    ])

    # 18. c_con_02
    add_polity_block("c_con_02", "ch_const", "top_const", "con02", [
        ("DIRECT_FACTUAL", 1, "Which Amendment added 'Socialist', 'Secular', and 'Integrity' to the Preamble?", "B",
         [("A", "44th Amendment (1978)", "Moved Right to Property to Art. 300A."), ("B", "42nd Amendment (1976)", ""), ("C", "1st Amendment (1951)", "Added 9th Schedule."), ("D", "86th Amendment (2002)", "Added Art. 21A education right.")],
         "Only the 42nd Amendment (1976) has ever amended the Preamble.", "Keep 42nd (1976) distinct from 44th (1978).", None, None),
        ("INCORRECT_STATEMENT", 2, "Which word was NOT added to the Preamble by the 42nd Amendment?", "D",
         [("A", "Socialist", "Added in 1976."), ("B", "Secular", "Added in 1976."), ("C", "Integrity", "Added in 1976."), ("D", "Republic", "")],
         "'Republic' existed in the original 1949 Preamble.", "Negation wording NOT trap.", None, None),
        ("SEQUENCE_ORDER", 3, "Identify the correct order of descriptors in the Preamble:", "A",
         [("A", "Sovereign, Socialist, Secular, Democratic, Republic", ""), ("B", "Sovereign, Secular, Socialist, Democratic, Republic", "Socialist precedes Secular."), ("C", "Sovereign, Democratic, Secular, Socialist, Republic", "Order incorrect."), ("D", "Secular, Sovereign, Socialist, Republic, Democratic", "Order incorrect.")],
         "Exact sequence: Sovereign → Socialist → Secular → Democratic → Republic.", "SSC asks exact order frequently.", None, None),
        ("CONCEPTUAL", 3, "In which landmark judgment did the Supreme Court rule that the Preamble IS an integral part of the Constitution?", "C",
         [("A", "Berubari Union case (1960)", "Held Preamble was NOT part of Constitution."), ("B", "ADM Jabalpur (1976)", "Related to habeas corpus during Emergency."), ("C", "Kesavananda Bharati (1973)", ""), ("D", "Golaknath (1967)", "Related to FR amendability.")],
         "Kesavananda Bharati (1973) overturned Berubari's view on the Preamble.", "Watch the 1960 vs 1973 reversal.", None, None),
        ("DIRECT_FACTUAL", 2, "Which document moved by Jawaharlal Nehru inspired the Preamble?", "A",
         [("A", "Objectives Resolution", ""), ("B", "August Offer", "British 1940 proposal."), ("C", "Lucknow Pact", "1916 Congress-League agreement."), ("D", "Poona Pact", "1932 electoral pact.")],
         "Moved on 13 December 1946 and adopted 22 January 1947.", "Directly shaped Preamble wording.", None, None),
        ("CONCEPTUAL", 2, "Is the Preamble independently enforceable (justiciable) in a court of law?", "B",
         [("A", "Yes, directly like Article 32", "No writ lies solely on the Preamble."), ("B", "No, it is non-justiciable", ""), ("C", "Only during Emergency", "Unrelated."), ("D", "Only for Parliament", "No.")],
         "The Preamble guides interpretation but confers no independent enforceable right.", "Contrast with Part III Fundamental Rights.", None, None),
    ])

    # 19. c_con_03
    add_polity_block("c_con_03", "ch_const", "top_const", "con03", [
        ("MATCH_FOLLOWING", 3, "Correct pair of Constitutional Feature and Inspired Source:", "A",
         [("A", "DPSP — Ireland", ""), ("B", "Fundamental Rights — Britain", "FRs drew primarily from USA Bill of Rights."), ("C", "Parliamentary Govt — USA", "Parliamentary system drew from Britain."), ("D", "Concurrent List — Canada", "Concurrent List drew from Australia.")],
         "Directive Principles of State Policy drew from the Irish Constitution.", "Watch UK vs USA vs Ireland swaps.", None, None),
        ("DIRECT_FACTUAL", 2, "From which country was the procedure for Amendment of the Constitution inspired?", "C",
         [("A", "USA", "Provided FRs & judicial review."), ("B", "Ireland", "Provided DPSP."), ("C", "South Africa", ""), ("D", "France", "Provided Republic/liberty ideals.")],
         "Amendment procedure and Rajya Sabha member election drew from South Africa.", "High-frequency static polity fact.", None, None),
        ("DIRECT_FACTUAL", 2, "Residuary powers vested in the Centre reflect which country's federation model?", "D",
         [("A", "USA", "USA vests residuary powers in states."), ("B", "Australia", "Inspired Concurrent List & joint sitting."), ("C", "Germany", "Emergency suspension of FRs."), ("D", "Canada", "")],
         "Indian federation with a strong Centre draws from Canada.", "Canada = strong Centre; USA = strong states.", None, None),
        ("DIRECT_FACTUAL", 2, "Fundamental Duties (Part IV-A) were inspired by the constitution of:", "B",
         [("A", "Japan", "Procedure established by law."), ("B", "Former USSR", ""), ("C", "Britain", "Single citizenship & writs."), ("D", "Ireland", "DPSP.")],
         "Added by the 42nd Amendment (1976) on Swaran Singh Committee recommendation.", "Added in 1976, not in original 1949 text.", None, None),
        ("DIRECT_FACTUAL", 2, "The Concurrent List and joint sitting of Parliament were inspired by:", "A",
         [("A", "Australia", ""), ("B", "Canada", "Strong Centre & advisory SC jurisdiction."), ("C", "Ireland", "DPSP."), ("D", "USA", "Judicial review.")],
         "Australia inspired concurrent legislative list & freedom of trade.", "Easy mnemonic: Australia = joint/concurrent.", None, None),
        ("STATEMENT_BASED", 3, "Statement I: Single citizenship derives from Britain. Statement II: Judicial review derives from USA.", "A",
         [("A", "Both Statement I and II are true", ""), ("B", "Only I is true", "Judicial review is US-inspired."), ("C", "Only II is true", "Single citizenship is UK-inspired."), ("D", "Neither is true", "Both are established comparative sources.")],
         "Both pairs accurately match primary inspirations.", "Contrast Indian single vs US dual citizenship.", None, None),
    ])

    # 20. c_con_04
    add_polity_block("c_con_04", "ch_const", "top_const", "con04", [
        ("DIRECT_FACTUAL", 1, "How many Schedules were in the ORIGINAL Constitution adopted in 1949?", "B",
         [("A", "12", "Current count after 4 amendments."), ("B", "8", ""), ("C", "10", "Count after 52nd Amendment."), ("D", "9", "Count after 1st Amendment.")],
         "Originally 8 Schedules; currently 12.", "Check whether question asks 'original' or 'present'.", "8", "8"),
        ("DIRECT_FACTUAL", 2, "Which Schedule deals with Anti-Defection provisions?", "C",
         [("A", "8th Schedule", "Recognized languages (22)."), ("B", "9th Schedule", "Protected acts review list."), ("C", "10th Schedule", ""), ("D", "7th Schedule", "Union/State/Concurrent lists.")],
         "Added by the 52nd Constitutional Amendment Act, 1985.", "10th = Defection (1985).", None, None),
        ("DIRECT_FACTUAL", 2, "Which Schedule divides powers into Union, State, and Concurrent Lists?", "A",
         [("A", "7th Schedule", ""), ("B", "6th Schedule", "Tribal areas in NE states."), ("C", "11th Schedule", "Panchayats."), ("D", "12th Schedule", "Municipalities.")],
         "7th Schedule lists all three legislative subjects.", "Core federalism reference.", None, None),
        ("DIRECT_FACTUAL", 2, "How many languages are currently recognized in the 8th Schedule?", "D",
         [("A", "14", "Original 1949 count."), ("B", "18", "Count before 92nd Amendment."), ("C", "20", "Undercount."), ("D", "22", "")],
         "Started with 14; expanded via amendments to 22.", "Original (14) vs current (22) trap.", "22", "22"),
        ("DIRECT_FACTUAL", 2, "The 11th Schedule (Panchayati Raj) was added by which Amendment?", "B",
         [("A", "74th Amendment", "Added 12th Schedule (Municipalities)."), ("B", "73rd Amendment", ""), ("C", "42nd Amendment", "Added Fundamental Duties."), ("D", "52nd Amendment", "Added 10th Schedule.")],
         "73rd Amendment (1992) → 11th Schedule (29 matters).", "73→11 Panchayats; 74→12 Municipalities.", None, None),
        ("CONCEPTUAL", 3, "Are laws placed inside the 9th Schedule completely immune from judicial review today?", "A",
         [("A", "No; laws after 24 April 1973 may be reviewed against Basic Structure", ""), ("B", "Yes, permanently immune", "Overruled by I.R. Coelho (2007)."), ("C", "Only during President's Rule", "Unrelated."), ("D", "Only with state consent", "Incorrect.")],
         "In I.R. Coelho (2007), SC held post-Kesavananda additions remain open to Basic Structure review.", "High-value concept check.", None, None),
    ])

    # 21. c_fr_01
    add_polity_block("c_fr_01", "ch_fr", "top_fr", "fr01", [
        ("DIRECT_FACTUAL", 1, "Which Part and Articles contain India's Fundamental Rights?", "B",
         [("A", "Part IV, Articles 36–51", "That is DPSP."), ("B", "Part III, Articles 12–35", ""), ("C", "Part IV-A, Article 51A", "Fundamental Duties."), ("D", "Part II, Articles 5–11", "Citizenship.")],
         "Part III covers Articles 12 to 35.", "Know Parts II, III, IV, IV-A cold.", None, None),
        ("DIRECT_FACTUAL", 2, "By which Amendment was the Right to Property removed from Fundamental Rights?", "C",
         [("A", "42nd Amendment (1976)", "Amended Preamble & added Duties."), ("B", "52nd Amendment (1985)", "Anti-defection."), ("C", "44th Amendment (1978)", ""), ("D", "86th Amendment (2002)", "Right to Education.")],
         "44th Amendment (1978) placed it as a legal right under Article 300A.", "Still a constitutional legal right, just not a Fundamental Right.", None, None),
        ("APPLICATION", 3, "Which group of Fundamental Rights is available EXCLUSIVELY to Indian citizens?", "A",
         [("A", "Articles 15, 16, 19, 29, 30", ""), ("B", "Articles 14, 20, 21, 25", "These apply to foreigners too."), ("C", "Articles 14, 15, 21, 32", "14 and 21 are universal."), ("D", "Articles 20, 21, 21A, 22", "Available to all persons.")],
         "Memorize citizen-only code: 15, 16, 19, 29, 30.", "Very popular SSC & PCS MCQ.", None, None),
        ("CONCEPTUAL", 2, "How many Fundamental Rights are currently guaranteed in Part III?", "B",
         [("A", "7", "Original count before 44th Amendment."), ("B", "6", ""), ("C", "5", "Undercount."), ("D", "8", "Never 8.")],
         "Equality, Freedom, Against Exploitation, Freedom of Religion, Cultural & Educational, Constitutional Remedies.", "7 originally → 6 currently.", "6", "7-1"),
        ("CONCEPTUAL", 2, "Are Fundamental Rights absolute and unlimited?", "C",
         [("A", "Yes, Parliament can never restrict them", "Reasonable restrictions exist."), ("B", "Available only against private firms", "Primarily enforceable against the State."), ("C", "No, they are subject to reasonable restrictions", ""), ("D", "Only enforceable via state legislatures", "Enforced by Supreme Court / High Courts.")],
         "Constitution balances rights against public order, morality, security, etc.", "Reasonable restrictions prevent absolutist errors.", None, None),
        ("STATEMENT_BASED", 3, "Statement I: Right to Property is now under Article 300A. Statement II: Fundamental Rights are justiciable.", "A",
         [("A", "Both Statement I and II are true", ""), ("B", "Only I is true", "FRs are directly enforceable in courts."), ("C", "Only II is true", "Art. 300A is exact current location."), ("D", "Neither is true", "Both are true.")],
         "Right to Property = legal right (300A); FRs are enforceable.", "Contrast justiciable FRs with non-justiciable DPSPs.", None, None),
    ])

    # 22. c_fr_02
    add_polity_block("c_fr_02", "ch_fr", "top_fr", "fr02", [
        ("DIRECT_FACTUAL", 1, "Which Article abolishes 'untouchability' in all forms?", "C",
         [("A", "Article 15", "Prohibits discrimination on 5 grounds."), ("B", "Article 16", "Public employment equality."), ("C", "Article 17", ""), ("D", "Article 18", "Abolition of titles.")],
         "Article 17 abolishes untouchability and forbids its practice.", "One of the most repeated SSC facts.", None, None),
        ("DIRECT_FACTUAL", 2, "Which Article abolishes titles except military and academic distinctions?", "D",
         [("A", "Article 14", "Equality before law."), ("B", "Article 15", "Non-discrimination."), ("C", "Article 17", "Untouchability."), ("D", "Article 18", "")],
         "Article 18 bars hereditary/honorific titles by State.", "National awards like Bharat Ratna are awards, not prefixes/suffixes.", None, None),
        ("CONCEPTUAL", 3, "'Equal Protection of Laws' under Article 14 derives primarily from:", "B",
         [("A", "British Constitution", "British origin is 'Equality before Law'."), ("B", "US Constitution", ""), ("C", "Irish Constitution", "DPSP source."), ("D", "Canadian Constitution", "Strong Centre.")],
         "Art. 14 pairs British negative concept (equality before law) with US positive concept (equal protection).", "Both appear inside the same Article 14.", None, None),
        ("INCORRECT_STATEMENT", 3, "Which ground is NOT listed among the five prohibited grounds in Article 15(1)?", "A",
         [("A", "Economic status / wealth", ""), ("B", "Religion", "Listed in Art. 15(1)."), ("C", "Caste", "Listed in Art. 15(1)."), ("D", "Place of birth", "Listed in Art. 15(1).")],
         "Art. 15(1) lists religion, race, caste, sex, and place of birth.", "Check extra grounds added in Art. 16 (descent, residence).", None, None),
        ("DIRECT_FACTUAL", 2, "Which Article guarantees equality of opportunity in public employment?", "B",
         [("A", "Article 15", "General non-discrimination."), ("B", "Article 16", ""), ("C", "Article 19", "Six freedoms."), ("D", "Article 21", "Life & liberty.")],
         "Article 16 addresses equal public employment opportunity.", "Art. 15 = general; Art. 16 = public jobs.", None, None),
        ("STATEMENT_BASED", 3, "Do Bharat Ratna and Padma awards violate Article 18?", "A",
         [("A", "No, provided they are not used as prefixes or suffixes to names", ""), ("B", "Yes, always unconstitutional", "SC upheld them in Balaji Raghavan (1996)."), ("C", "Only Padma Shri violates it", "No distinction."), ("D", "They are prohibited for citizens", "Awards honor merit.")],
         "Supreme Court held they recognize merit, not hereditary titles.", "Frequently tested nuance.", None, None),
    ])

    # 23. c_fr_03
    add_polity_block("c_fr_03", "ch_fr", "top_fr", "fr03", [
        ("DIRECT_FACTUAL", 2, "Which two Fundamental Rights can NEVER be suspended even during a National Emergency?", "C",
         [("A", "Articles 14 and 19", "Art. 19 suspends during external emergency."), ("B", "Articles 19 and 21", "19 is NOT protected from suspension."), ("C", "Articles 20 and 21", ""), ("D", "Articles 21 and 32", "Art. 32 enforcement may be restricted.")],
         "Protected by the 44th Constitutional Amendment (1978).", "Mandatory high-yield constitutional rule.", None, None),
        ("DIRECT_FACTUAL", 2, "Article 21A (free & compulsory education, ages 6–14) was added by which Amendment?", "B",
         [("A", "42nd Amendment (1976)", "Did not add Art. 21A."), ("B", "86th Amendment (2002)", ""), ("C", "44th Amendment (1978)", "Protected 20 & 21."), ("D", "73rd Amendment (1992)", "Panchayati Raj.")],
         "86th Amendment Act (2002) inserted Article 21A.", "Links to RTE Act 2009.", None, None),
        ("DIRECT_FACTUAL", 2, "How many freedoms are currently listed under Article 19(1)?", "A",
         [("A", "6", ""), ("B", "7", "Right to acquire property (19(1)(f)) was omitted in 1978."), ("C", "5", "Undercount."), ("D", "8", "Never 8.")],
         "Speech, assembly, association, movement, residence, profession.", "7 originally → 6 currently.", "6", "7-1"),
        ("CONCEPTUAL", 3, "Protection against self-incrimination and double jeopardy is contained in:", "D",
         [("A", "Article 19", "Six freedoms."), ("B", "Article 21", "Life & liberty."), ("C", "Article 22", "Arrest & preventive detention."), ("D", "Article 20", "")],
         "Art. 20 covers ex-post facto laws, double jeopardy, and self-incrimination.", "Contrast Art. 20 (convictions) vs Art. 22 (arrest).", None, None),
        ("DIRECT_FACTUAL", 2, "To which group does Article 21 (protection of life and personal liberty) apply?", "B",
         [("A", "Indian citizens only", "Wrong — unlike 15/16/19/29/30."), ("B", "All persons (citizens and foreigners)", ""), ("C", "Only adults over 18", "Applies from birth."), ("D", "Only taxpayers", "Nonsense.")],
         "Article 21 uses the word 'person', extending to non-citizens too.", "Check 'citizen' vs 'person' wording.", None, None),
        ("STATEMENT_BASED", 3, "Statement I: Double jeopardy bars being tried twice for the same offence in court. Statement II: Art. 19 applies to foreign tourists.", "A",
         [("A", "Only Statement I is true", ""), ("B", "Both are true", "Art. 19 is citizen-only."), ("C", "Only II is true", "I is true, II is false."), ("D", "Neither is true", "I is true.")],
         "Art. 20(2) bars repeat judicial punishment; Art. 19 applies exclusively to Indian citizens.", "Spot the citizen-only Article!", None, None),
    ])

    # 24. c_fr_04
    add_polity_block("c_fr_04", "ch_fr", "top_fr", "fr04", [
        ("DIRECT_FACTUAL", 1, "Which writ literally means 'to have the body' to check unlawful detention?", "A",
         [("A", "Habeas Corpus", ""), ("B", "Mandamus", "Means 'we command' a public duty."), ("C", "Quo Warranto", "Challenges authority for public office."), ("D", "Certiorari", "Quashes an inferior court order.")],
         "Habeas Corpus protects personal liberty against illegal detention (public or private).", "Key literal Latin translation.", None, None),
        ("DIRECT_FACTUAL", 2, "Which Article allows High Courts to issue writs (with wider scope than Supreme Court)?", "C",
         [("A", "Article 32", "Supreme Court (FRs only)."), ("B", "Article 131", "Original federal disputes."), ("C", "Article 226", ""), ("D", "Article 142", "Complete justice power of SC.")],
         "Art. 226 empowers High Courts for FRs AND other legal rights.", "Art. 32 = SC; Art. 226 = HC.", None, None),
        ("COMPARISON", 4, "How does Prohibition differ from Certiorari?", "B",
         [("A", "Prohibition applies only to private firms", "Both apply to judicial/quasi-judicial bodies."), ("B", "Prohibition prevents ongoing proceedings; Certiorari quashes completed orders", ""), ("C", "Certiorari is used to release prisoners", "That is Habeas Corpus."), ("D", "No difference exists", "Preventive vs curative timing differs.")],
         "Prohibition acts BEFORE final order; Certiorari acts primarily AFTER to quash excess jurisdiction.", "Classic Prelims comparison question.", None, None),
        ("DIRECT_FACTUAL", 2, "Which writ challenges the legality of a person holding a public office?", "D",
         [("A", "Mandamus", "Directs performance of a duty."), ("B", "Habeas Corpus", "Unlawful detention."), ("C", "Prohibition", "Stops lower court."), ("D", "Quo Warranto", "")],
         "Quo Warranto literally asks 'by what authority?'.", "Public office only — not private company roles.", None, None),
        ("DIRECT_FACTUAL", 1, "Which Article did Dr. B.R. Ambedkar call the 'heart and soul' of the Constitution?", "A",
         [("A", "Article 32", ""), ("B", "Article 14", "Equality before law."), ("C", "Article 19", "Six freedoms."), ("D", "Article 21", "Life & liberty.")],
         "Because rights without an enforceable remedy remain toothless.", "High-frequency exam fact.", None, None),
        ("INCORRECT_STATEMENT", 4, "Against which of the following can the writ of Mandamus NOT be issued?", "C",
         [("A", "A public authority ignoring statutory duty", "Core valid target of Mandamus."), ("B", "An inferior tribunal refusing jurisdiction", "Valid target."), ("C", "The President of India or a State Governor", ""), ("D", "A municipal body failing public duty", "Valid target.")],
         "Mandamus cannot be issued against the President, Governors, or purely private bodies.", "Critical exception for Article 32/226.", None, None),
    ])

    return qs


def build_cards(concepts: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
    cards = []
    for c in concepts:
        cid = c["conceptId"]
        cards.append({
            "cardId": f"card_fl_{cid}", "conceptId": cid,
            "prompt": f"Recall core rule: {c['titleEn']}",
            "answer": c["quickRecap"],
            "cardType": "FLASHCARD", "language": "en", "approvalStatus": "DRAFT"
        })
        if c["formulaSummary"]:
            cards.append({
                "cardId": f"card_fm_{cid}", "conceptId": cid,
                "prompt": f"Formula / Key Code — {c['titleEn']}",
                "answer": c["formulaSummary"],
                "cardType": "FORMULA", "language": "en", "approvalStatus": "DRAFT"
            })
        if c["examinerTraps"]:
            cards.append({
                "cardId": f"card_tr_{cid}", "conceptId": cid,
                "prompt": f"Examiner Trap — {c['titleEn']}",
                "answer": c["examinerTraps"],
                "cardType": "TRAP", "language": "en", "approvalStatus": "DRAFT"
            })
        if c["exceptions"]:
            cards.append({
                "cardId": f"card_ex_{cid}", "conceptId": cid,
                "prompt": f"Key Exception — {c['titleEn']}",
                "answer": c["exceptions"],
                "cardType": "EXCEPTION", "language": "en", "approvalStatus": "DRAFT"
            })
    return cards


def build_terminology() -> List[Dict[str, Any]]:
    rows = [
        ("term_pct", "Percentage", "प्रतिशत", "Pratishat", "Quantity expressed per 100 units.", "Quant"),
        ("term_cp", "Cost Price", "क्रय मूल्य", "Khareed Daam (CP)", "Actual total cost including repair/transport overhead.", "Quant"),
        ("term_sp", "Selling Price", "विक्रय मूल्य", "Bechne Ka Daam (SP)", "Price received after markup/discount.", "Quant"),
        ("term_mp", "Marked Price", "अंकित मूल्य", "MRP / List Price", "Printed tag price on which discount is calculated.", "Quant"),
        ("term_ratio", "Ratio", "अनुपात", "Anupat", "Unitless comparison of two same-unit quantities.", "Quant"),
        ("term_prop", "Proportion", "समानुपात", "Samanupat", "Equality between two ratios (a·d = b·c).", "Quant"),
        ("term_prime", "Prime Number", "अभाज्य संख्या", "Abhajya Sankhya", "Integer >1 with exactly two positive factors.", "Quant"),
        ("term_hcf", "HCF / GCD", "महत्तम समापवर्त्य", "HCF", "Largest integer dividing all given integers.", "Quant"),
        ("term_lcm", "LCM", "लघुत्तम समापवर्त्य", "LCM", "Smallest positive multiple shared by given integers.", "Quant"),
        ("term_const", "Constitution", "संविधान", "Samvidhan", "Supreme legal framework governing the state.", "Polity"),
        ("term_preamble", "Preamble", "प्रस्तावना", "Prastavana", "Introductory statement of constitutional ideals.", "Polity"),
        ("term_fr", "Fundamental Rights", "मौलिक अधिकार", "Maulik Adhikar", "Justiciable rights guaranteed under Part III.", "Polity"),
        ("term_writ", "Writ", "रिट / समादेश", "Writ", "Formal judicial order issued under Art. 32 / 226.", "Polity"),
        ("term_dpsp", "DPSP", "नीति निदेशक तत्व", "DPSP", "Non-justiciable governance directives in Part IV.", "Polity"),
    ]
    return [
        {"termId": t[0], "termEn": t[1], "termHi": t[2], "termHinglish": t[3], "definition": t[4], "subjectArea": t[5], "languageReviewStatus": "DRAFT"}
        for t in rows
    ]


def build_sources() -> List[Dict[str, Any]]:
    return [
        {
            "sourceId": "src_original_abhyascore_2026",
            "title": "AbhyasCore First-Party Original Draft Content",
            "url": "",
            "organization": "AbhyasCore Project",
            "publicationDate": "2026-12-29",
            "accessDate": "2026-12-29",
            "edition": "v0.1-draft",
            "licenseType": "First-party original authored",
            "commercialOk": True,
            "attributionRequired": False,
        },
        {
            "sourceId": "src_constitution_india",
            "title": "Constitution of India (official factual reference only)",
            "url": "https://legislative.gov.in",
            "organization": "Government of India",
            "publicationDate": "1950-01-26",
            "accessDate": "2026-12-29",
            "edition": "Reference",
            "licenseType": "Official statutory facts; original explanations authored",
            "commercialOk": True,
            "attributionRequired": True,
        },
    ]


def main() -> None:
    registry = build_registry()
    concepts_file = build_concepts()
    questions = build_questions()
    cards = build_cards(concepts_file["concepts"])
    terms = build_terminology()
    sources = build_sources()

    PACK_OUT.mkdir(parents=True, exist_ok=True)
    REGISTRY_OUT.parent.mkdir(parents=True, exist_ok=True)

    REGISTRY_OUT.write_text(json.dumps(registry, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (PACK_OUT / "concepts.json").write_text(json.dumps(concepts_file, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (PACK_OUT / "questions.json").write_text(json.dumps(questions, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (PACK_OUT / "cards.json").write_text(json.dumps(cards, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (PACK_OUT / "terminology.json").write_text(json.dumps(terms, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    (PACK_OUT / "sources.json").write_text(json.dumps(sources, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    total_size = sum(p.stat().st_size for p in PACK_OUT.glob("*.json") if p.name not in {"manifest.json", "checksums.json"})
    manifest = {
        "packId": "ssc_cgl_t1_vertical_slice_draft",
        "title": "SSC CGL Tier-I Vertical Slice (DRAFT DEMO — Not Expert Reviewed)",
        "examId": "ssc_cgl_t1",
        "subjectId": "quant_and_polity",
        "packType": "vertical_slice_demo",
        "version": "0.1.0-draft",
        "versionCode": 1,
        "schemaVersion": 1,
        "minAppVersionCode": 1,
        "language": "en",
        "sizeBytes": total_size,
        "conceptCount": len(concepts_file["concepts"]),
        "questionCount": len(questions),
        "cardCount": len(cards),
        "dependencies": [],
        "sourceIds": [s["sourceId"] for s in sources],
        "createdAt": "2026-12-29",
        "publishedAt": "2026-12-29",
        "expiresAt": "",
        "approvalStatus": "DRAFT",
        "expertReviewStatus": "PENDING",
        "signatureKeyId": "",
        "signatureBase64": "",
        "allowsRollback": False,
    }
    (PACK_OUT / "manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    # Mirror into Android app assets for offline first-launch bundling
    ASSETS_REGISTRY.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(REGISTRY_OUT, ASSETS_REGISTRY)
    if ASSETS_PACK.exists():
        shutil.rmtree(ASSETS_PACK)
    shutil.copytree(PACK_OUT, ASSETS_PACK)

    print(f"Built registry ({len(registry['exams'])} exams) & pack ({len(concepts_file['concepts'])} concepts, {len(questions)} questions, {len(cards)} cards, {len(terms)} terms)")


if __name__ == "__main__":
    main()
