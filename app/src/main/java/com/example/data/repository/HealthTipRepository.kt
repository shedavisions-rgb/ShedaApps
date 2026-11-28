package com.example.data.repository

import com.example.data.model.CyclePhase
import com.example.data.model.HealthTip
import com.example.data.model.TipCategory

object HealthTipRepository {

    val allTips: List<HealthTip> = listOf(
        // === MENSTRUAL PHASE TIPS ===
        HealthTip(
            id = "m_food_1",
            phase = CyclePhase.MENSTRUAL,
            category = TipCategory.NUTRITION,
            title = "Iron & Mineral Replenishment",
            summary = "Restore lost iron and soothe uterine muscles with warm, easily digestible nutrient-dense foods.",
            detailedAdvice = "During menstruation, blood loss can lower your ferritin and iron levels, leading to fatigue. Pair non-heme iron (lentils, spinach, beans) with Vitamin C (bell peppers, lemon, berries) for up to 3x higher absorption.",
            items = listOf(
                "Warm Lentil & Spinach Soup",
                "Wild Caught Salmon (Omega-3s)",
                "Bone Broth or Mineral Veggie Broth",
                "Steamed Broccoli & Lemon",
                "Dark Chocolate (>75% cacao for magnesium)"
            ),
            tag = "Superfoods"
        ),
        HealthTip(
            id = "m_food_2",
            phase = CyclePhase.MENSTRUAL,
            category = TipCategory.NUTRITION,
            title = "Anti-Cramp Herbal Teas",
            summary = "Warm herbal infusions inhibit inflammatory prostaglandins and gently ease uterine cramping.",
            detailedAdvice = "Ginger tea has been clinically proven to be as effective as ibuprofen for reducing menstrual pain. Chamomile raises urinary levels of glycine, a compound that relaxes muscle spasms.",
            items = listOf(
                "Fresh Ginger & Honey Infusion (Anti-inflammatory)",
                "Chamomile Lavender Tea (Muscle relaxant)",
                "Red Raspberry Leaf Tea (Uterine tonic)",
                "Cinnamon & Clove Warm Brew"
            ),
            tag = "Herbal Elixirs"
        ),
        HealthTip(
            id = "m_todo_1",
            phase = CyclePhase.MENSTRUAL,
            category = TipCategory.THINGS_TO_DO,
            title = "Warmth & Deep Rest Rituals",
            summary = "Honour your body's winter phase by conserving energy, keeping warm, and reducing external stressors.",
            detailedAdvice = "Your basal body temperature drops and energy naturally declines. Apply a heating pad or hot water bottle to your lower abdomen and lower back. Wrap yourself in cozy layers and prioritize an extra hour of sleep.",
            items = listOf(
                "Apply warm heat pad for 20-30 min on pelvic area",
                "Take a warm Epsom salt bath with lavender oil",
                "Wear cozy socks to keep extremities warm",
                "Say 'no' to non-urgent social obligations without guilt",
                "Aim for 8 to 9.5 hours of uninterrupted sleep"
            ),
            tag = "Self-Care"
        ),
        HealthTip(
            id = "m_workout_1",
            phase = CyclePhase.MENSTRUAL,
            category = TipCategory.WORKOUT,
            title = "Restorative Movement & Yin Yoga",
            summary = "Avoid high-impact strenuous workouts. Opt for gentle stretching that opens the hips and pelvis.",
            detailedAdvice = "Intense cardio during heavy flow days can spike cortisol and worsen fatigue. Gentle pelvic stretches promote circulation to relieve stagnation and ease lower back tightness.",
            items = listOf(
                "Reclined Bound Angle Pose (Supta Baddha Konasana)",
                "Child's Pose (Balasana) with wide knees",
                "Cat-Cow gentle spinal mobility (5 mins)",
                "Slow, mindful 15-20 min nature walk",
                "Legs-Up-The-Wall (Viparita Karani) before bed"
            ),
            tag = "Gentle Flow"
        ),
        HealthTip(
            id = "m_comfort_1",
            phase = CyclePhase.MENSTRUAL,
            category = TipCategory.CRAMP_RELIEF,
            title = "Holistic Cramp & Backache Relief",
            summary = "Target the root causes of menstrual pain through acupressure, magnesium, and hydration.",
            detailedAdvice = "Prostaglandins cause the uterine muscles to contract. Magnesium naturally calms smooth muscle tissue, and gentle circular massage with clary sage or lavender essential oil reduces tension.",
            items = listOf(
                "Acupressure Point SP6 (Sanyinjiao, 4 fingers above inner ankle)",
                "Magnesium Glycinate (200-300mg with warm water)",
                "Hydrate with warm water and pinch of sea salt",
                "Avoid icy beverages, excess sodium, and refined sugar"
            ),
            tag = "Pain Relief"
        ),

        // === FOLLICULAR PHASE TIPS ===
        HealthTip(
            id = "f_food_1",
            phase = CyclePhase.FOLLICULAR,
            category = TipCategory.NUTRITION,
            title = "Estrogen-Supporting Superfoods",
            summary = "Support developing ovarian follicles with vibrant raw vegetables, fermented foods, and healthy fats.",
            detailedAdvice = "As estrogen climbs, your metabolism becomes more efficient at utilizing carbohydrates for fuel. Incorporate probiotic fermented foods to assist your liver and gut in metabolizing estrogen cleanly.",
            items = listOf(
                "Kimchi, Sauerkraut & Kefir (Gut microbiome)",
                "Avocados & Extra Virgin Olive Oil",
                "Pumpkin Seeds & Flaxseeds (Seed cycling phase 1)",
                "Vibrant colorful salad bowls with microgreens",
                "Citrus fruits, Kiwi & Strawberries"
            ),
            tag = "Metabolic Fuel"
        ),
        HealthTip(
            id = "f_todo_1",
            phase = CyclePhase.FOLLICULAR,
            category = TipCategory.THINGS_TO_DO,
            title = "Creativity, Planning & New Beginnings",
            summary = "Rising estrogen enhances neuroplasticity, memory retention, and enthusiasm for new projects.",
            detailedAdvice = "Your brain's verbal and analytical centers are firing on all cylinders. This is the optimal time of the month to start a new habit, brainstorm creative ventures, or reorganize your schedule.",
            items = listOf(
                "Map out monthly goals and new creative projects",
                "Schedule challenging meetings or learning sessions",
                "Declutter your workspace and organize your wardrobe",
                "Try a new hobby, recipe, or workout routine",
                "Plan exciting weekend getaways or social outings"
            ),
            tag = "Productivity"
        ),
        HealthTip(
            id = "f_workout_1",
            phase = CyclePhase.FOLLICULAR,
            category = TipCategory.WORKOUT,
            title = "Cardio, Dance & Progressive Strength",
            summary = "Take advantage of higher stamina, faster recovery times, and increased pain tolerance.",
            detailedAdvice = "With glycogen storage peaking and joints well-lubricated, your body responds exceptionally well to high-energy workouts and building lean muscle mass.",
            items = listOf(
                "High-Intensity Interval Training (HIIT) 20-30 mins",
                "Dynamic Vinyasa or Power Yoga",
                "Running, cycling, or energetic dance workouts",
                "Progressive overload resistance training",
                "Hiking outdoors with friends"
            ),
            tag = "High Energy"
        ),

        // === OVULATORY PHASE TIPS ===
        HealthTip(
            id = "o_food_1",
            phase = CyclePhase.OVULATORY,
            category = TipCategory.NUTRITION,
            title = "Antioxidant & Glutathione Boosters",
            summary = "Protect egg cellular health and optimize hormone conjugation with antioxidant-dense whole foods.",
            detailedAdvice = "Your body experiences a sharp peak in estrogen and luteinizing hormone (LH). Antioxidants like glutathione and vitamin E shield ovarian tissue from oxidative stress.",
            items = listOf(
                "Wild Blueberries, Blackberries & Pomegranate",
                "Cruciferous Veggies: Broccoli, Brussels Sprouts & Arugula",
                "Sunflower Seeds & Sesame Seeds",
                "Cold-Pressed Coconut Water & Electrolytes",
                "Wild Asparagus, Spinach & Artichokes"
            ),
            tag = "Glow Foods"
        ),
        HealthTip(
            id = "o_todo_1",
            phase = CyclePhase.OVULATORY,
            category = TipCategory.THINGS_TO_DO,
            title = "Social Connection & Confidence",
            summary = "Testosterone and estrogen peaks boost charisma, verbal fluency, and social magnetism.",
            detailedAdvice = "Your vocal pitch softens, skin glows, and confidence is naturally heightened. Leverage this communicative window for public presentations, important conversations, or romantic dates.",
            items = listOf(
                "Deliver important pitches or host group events",
                "Connect deeply with friends or partner",
                "Express gratitude and build community bonds",
                "Capture photos/portraits when skin radiance is at peak",
                "Engage in vibrant intellectual discussions"
            ),
            tag = "Radiance"
        ),
        HealthTip(
            id = "o_workout_1",
            phase = CyclePhase.OVULATORY,
            category = TipCategory.WORKOUT,
            title = "Peak Power & Personal Bests",
            summary = "Push for strength personal records, high-energy group fitness, and explosive movements.",
            detailedAdvice = "Surging testosterone enables maximum power output and fast recovery. Note: Estrogen increases joint laxity slightly, so ensure proper warm-ups before lifting heavy.",
            items = listOf(
                "Heavy barbell / dumbbell resistance training",
                "Sprint intervals or track workouts",
                "Boxing, martial arts, or spin classes",
                "Full-body dynamic plyometrics",
                "Complete 10-minute dynamic warm-up beforehand"
            ),
            tag = "Peak Performance"
        ),

        // === LUTEAL PHASE TIPS ===
        HealthTip(
            id = "l_food_1",
            phase = CyclePhase.LUTEAL,
            category = TipCategory.NUTRITION,
            title = "Magnesium, B6 & Complex Carbohydrates",
            summary = "Balance blood sugar and prevent PMS mood drops with serotonin-building complex carbohydrates.",
            detailedAdvice = "Your metabolic rate naturally speeds up by 100-300 kcal/day, but insulin sensitivity dips. Swap quick sugars for slow-burning complex carbs (sweet potatoes, brown rice, oats) to sustain steady mood and energy.",
            items = listOf(
                "Roasted Sweet Potatoes & Butternut Squash",
                "Rolled Oats with Cinnamon & Chia Seeds",
                "Bananas (Rich in Vitamin B6 to reduce bloating)",
                "Sesame & Sunflower Seeds (Seed cycling phase 2)",
                "Almonds, Walnuts & Pumpkin Seeds (Magnesium)",
                "Warm herbal peppermint & lemon balm tea"
            ),
            tag = "PMS Defense"
        ),
        HealthTip(
            id = "l_todo_1",
            phase = CyclePhase.LUTEAL,
            category = TipCategory.THINGS_TO_DO,
            title = "Mindful Boundaries & Nesting",
            summary = "Progesterone encourages introspection, organization, and healthy boundary-setting.",
            detailedAdvice = "You may notice a natural urge to finish pending administrative tasks, clean your home, or spend quiet evenings journaling. Protect your peace by saying no to draining environments.",
            items = listOf(
                "Wrap up loose ends and administrative tasks",
                "Declutter your living space and create a calm sanctuary",
                "Evening journaling for emotional reflection",
                "Dim artificial lighting 1 hour before sleep",
                "Drink a warm mug of magnesium water before bed"
            ),
            tag = "Nurture & Nest"
        ),
        HealthTip(
            id = "l_comfort_1",
            phase = CyclePhase.LUTEAL,
            category = TipCategory.CRAMP_RELIEF,
            title = "Soothing Bloating, Breast Tenderness & Mood",
            summary = "Counteract water retention, breast swelling, and irritability with targeted natural remedies.",
            detailedAdvice = "Dandelion root tea acts as a gentle potassium-sparing diuretic to reduce water retention. Avoid excess caffeine which can exacerbate breast sensitivity and anxiety.",
            items = listOf(
                "Roasted Dandelion Root Tea (Reduces bloating)",
                "Warm Golden Milk (Turmeric, ginger, black pepper, oat milk)",
                "Switch to decaf or green tea in the afternoon",
                "Wear comfortable, wireless supportive bras",
                "Practice 4-7-8 diaphragmatic breathing for 5 minutes"
            ),
            tag = "Calming Ritual"
        ),
        HealthTip(
            id = "l_workout_1",
            phase = CyclePhase.LUTEAL,
            category = TipCategory.WORKOUT,
            title = "Pilates, Moderate Strength & Flow",
            summary = "Transition from high-intensity to low-impact strength, barre, and steady-state movement.",
            detailedAdvice = "As body temperature increases and progesterone rises, high-intensity cardio can feel unduly taxing. Moderate resistance training and Pilates keep muscles toned without over-stressing adrenals.",
            items = listOf(
                "Mat Pilates & Core Stability (20-30 mins)",
                "Moderate tempo bodyweight resistance",
                "Steady-state incline walking (Zone 2 cardio)",
                "Slow Hatha Yoga or mobility stretches",
                "Swimming at a relaxed, steady pace"
            ),
            tag = "Low Impact"
        )
    )

    fun getTipsForPhase(phase: CyclePhase): List<HealthTip> {
        return allTips.filter { it.phase == phase }
    }

    fun getTipsByCategory(category: TipCategory): List<HealthTip> {
        return allTips.filter { it.category == category }
    }
}
