package com.example.data

import com.example.model.Subject

data class RevisionNoteTopic(
    val id: String,
    val subject: Subject,
    val chapter: String,
    val weightage: String,
    val keyPoints: List<String>
)

data class NcertBookItem(
    val id: String,
    val subject: Subject,
    val classLevel: String,
    val title: String,
    val chaptersSummary: String,
    val chapterCount: Int,
    val officialUrl: String
)

data class MindMapBranch(
    val heading: String,
    val items: List<String>
)

data class MindMapTopic(
    val id: String,
    val subject: Subject,
    val centralTitle: String,
    val subtitle: String,
    val branches: List<MindMapBranch>
)

data class PyqItem(
    val id: Int,
    val subject: Subject,
    val examTag: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object StudyContentData {

    val revisionNotes: List<RevisionNoteTopic> = listOf(
        RevisionNoteTopic(
            id = "m1",
            subject = Subject.MATHEMATICS,
            chapter = "Quadratic Equations & Progressions",
            weightage = "High • 2–3 Qs",
            keyPoints = listOf(
                "For ax² + bx + c = 0: α + β = −b/a, αβ = c/a, D = b² − 4ac.",
                "Condition for common root between a₁x²+b₁x+c₁=0 & a₂x²+b₂x+c₂=0: (b₁c₂ − b₂c₁)(a₁b₂ − a₂b₁) = (c₁a₂ − c₂a₁)².",
                "AM ≥ GM ≥ HM for positive real numbers (equality when all terms are equal).",
                "Sum of first n cubes: [n(n+1)/2]²; squares: n(n+1)(2n+1)/6."
            )
        ),
        RevisionNoteTopic(
            id = "m2",
            subject = Subject.MATHEMATICS,
            chapter = "Definite Integration & Properties",
            weightage = "Very High • 2–3 Qs",
            keyPoints = listOf(
                "King's Property: ∫ₐᵇ f(x) dx = ∫ₐᵇ f(a + b − x) dx.",
                "Queen's Property: ∫₀²ᵃ f(x) dx = ∫₀ᵃ [f(x) + f(2a − x)] dx.",
                "Even/Odd: ∫₋ₐᵃ f(x) dx = 2∫₀ᵃ f(x) dx if even; 0 if odd.",
                "Newton–Leibniz Rule: d/dx ∫_{g(x)}^{h(x)} f(t) dt = f(h(x))h'(x) − f(g(x))g'(x)."
            )
        ),
        RevisionNoteTopic(
            id = "m3",
            subject = Subject.MATHEMATICS,
            chapter = "Vectors & 3D Geometry",
            weightage = "Very High • 3–4 Qs",
            keyPoints = listOf(
                "Shortest distance between skew lines r⃗ = a⃗₁ + λb⃗₁ & r⃗ = a⃗₂ + μb⃗₂ is |(a⃗₂ − a⃗₁)·(b⃗₁ × b⃗₂)| / |b⃗₁ × b⃗₂|.",
                "Scalar Triple Product [a⃗ b⃗ c⃗] = a⃗·(b⃗ × c⃗); zero when vectors are coplanar.",
                "Vector Triple Product: a⃗ × (b⃗ × c⃗) = (a⃗·c⃗)b⃗ − (a⃗·b⃗)c⃗.",
                "Area of triangle ABC = ½ |AB⃗ × AC⃗|; area of parallelogram = |a⃗ × b⃗|."
            )
        ),
        RevisionNoteTopic(
            id = "m4",
            subject = Subject.MATHEMATICS,
            chapter = "Matrices & Determinants",
            weightage = "High • 2 Qs",
            keyPoints = listOf(
                "For n×n matrix A: A(adj A) = (adj A)A = |A| I.",
                "|adj A| = |A|^(n−1) and |adj(adj A)| = |A|^((n−1)²).",
                "|kA| = kⁿ |A| and (AB)⁻¹ = B⁻¹ A⁻¹.",
                "Cramer's Rule: unique solution if Δ ≠ 0; infinite if Δ = Δₓ = Δᵧ = Δ_z = 0 (consistent)."
            )
        ),
        RevisionNoteTopic(
            id = "p1",
            subject = Subject.PHYSICS,
            chapter = "Electrostatics & Capacitors",
            weightage = "Very High • 3 Qs",
            keyPoints = listOf(
                "Gauss's Law: ∮ E⃗·dA⃗ = q_enclosed / ε₀.",
                "Electric dipole torque: τ⃗ = p⃗ × E⃗; Potential energy: U = −p⃗·E⃗.",
                "Energy density in electric field: u = ½ ε₀ E² (with dielectric: ½ Kε₀ E²).",
                "Parallel plate capacitor with slab thickness t & dielectric K: C = ε₀A / (d − t + t/K)."
            )
        ),
        RevisionNoteTopic(
            id = "p2",
            subject = Subject.PHYSICS,
            chapter = "Current Electricity & EMI",
            weightage = "Very High • 3–4 Qs",
            keyPoints = listOf(
                "Wheatstone Bridge balanced when R₁/R₂ = R₃/R₄ (no current in galvanometer).",
                "Drift velocity v_d = eEτ/m; Current I = neAv_d; Resistivity ρ = m/(ne²τ).",
                "Faraday's Law: ε = −N dφ/dt; Motional emf in rotating rod: ε = ½ BωL².",
                "Series LCR impedance: Z = √[R² + (X_L − X_C)²]; Resonance: ω₀ = 1/√(LC)."
            )
        ),
        RevisionNoteTopic(
            id = "p3",
            subject = Subject.PHYSICS,
            chapter = "Thermodynamics & KTG",
            weightage = "High • 2–3 Qs",
            keyPoints = listOf(
                "First Law: Q = ΔU + W, where ΔU = nC_V ΔT always for an ideal gas.",
                "Adiabatic process: PV^γ = const, TV^(γ−1) = const, W = (P₁V₁ − P₂V₂)/(γ − 1).",
                "Degrees of freedom f: Monatomic = 3 (γ=5/3), Diatomic rigid = 5 (γ=7/5).",
                "RMS speed v_rms = √(3RT/M); Average KE per molecule = (3/2)k_B T."
            )
        ),
        RevisionNoteTopic(
            id = "p4",
            subject = Subject.PHYSICS,
            chapter = "Modern Physics & Semiconductors",
            weightage = "Very High • 3–4 Qs",
            keyPoints = listOf(
                "Photoelectric equation: K_max = hc/λ − φ₀ = eV₀ (hc ≈ 1240 eV·nm).",
                "Bohr orbit: rₙ = 0.529 n²/Z Å, Eₙ = −13.6 Z²/n² eV, vₙ ∝ Z/n.",
                "de Broglie wavelength: λ = h/p = 12.27/√V Å (for electron).",
                "De Morgan's laws: (A·B)' = A' + B' and (A + B)' = A'·B'."
            )
        ),
        RevisionNoteTopic(
            id = "c1",
            subject = Subject.CHEMISTRY,
            chapter = "Chemical Bonding & Coordination",
            weightage = "Very High • 3–4 Qs",
            keyPoints = listOf(
                "Hybridisation = ½(Valence e⁻ + Monovalent atoms − Cation charge + Anion charge).",
                "Bond order (MOT) = ½(N_b − N_a); higher BO ⇒ shorter bond length & higher stability.",
                "Spectrochemical series: I⁻ < Br⁻ < Cl⁻ < F⁻ < OH⁻ < H₂O < NH₃ < en < CN⁻ < CO.",
                "Spin-only magnetic moment: μ = √[n(n+2)] BM (n = unpaired electrons)."
            )
        ),
        RevisionNoteTopic(
            id = "c2",
            subject = Subject.CHEMISTRY,
            chapter = "Electrochemistry & Kinetics",
            weightage = "High • 2–3 Qs",
            keyPoints = listOf(
                "Nernst Equation (298 K): E = E° − (0.059/n) log Q.",
                "ΔG° = −nFE°_cell = −RT ln K_eq.",
                "Zero order: t₁/₂ = [R]₀/(2k). First order: k = (2.303/t) log(a/(a−x)), t₁/₂ = 0.693/k.",
                "Arrhenius: ln(k₂/k₁) = (E_a/R)(1/T₁ − 1/T₂)."
            )
        ),
        RevisionNoteTopic(
            id = "c3",
            subject = Subject.CHEMISTRY,
            chapter = "Organic Reactions Quick Sheet",
            weightage = "Very High • 4–5 Qs",
            keyPoints = listOf(
                "Sₙ1 favours 3° carbocation & polar protic solvent (racemisation); Sₙ2 favours 1° & polar aprotic (inversion).",
                "Aldol: requires α-H, gives β-hydroxy aldehyde/ketone → α,β-unsaturated carbonyl on heating.",
                "Cannizzaro: NO α-H (e.g., HCHO, PhCHO), disproportionates in conc. NaOH to alcohol + carboxylate.",
                "Lucas test: 3° immediate turbidity, 2° ~5 min, 1° only on heating."
            )
        ),
        RevisionNoteTopic(
            id = "c4",
            subject = Subject.CHEMISTRY,
            chapter = "Solutions & Chemical Equilibrium",
            weightage = "High • 2 Qs",
            keyPoints = listOf(
                "Colligative properties: ΔT_b = i K_b m, ΔT_f = i K_f m, π = iCRT.",
                "van 't Hoff factor: i = 1 + (n−1)α (dissociation); i = 1 − α + α/n (association).",
                "Relation between K_p and K_c: K_p = K_c (RT)^(Δn_g).",
                "Henderson equation (buffer): pH = pK_a + log([Salt]/[Acid])."
            )
        )
    )

    val ncertBooks: List<NcertBookItem> = listOf(
        NcertBookItem(
            id = "nc_p11_1", Subject.PHYSICS, "Class 11", "Physics Part I",
            "Units & Measurements, Motion, Laws of Motion, Work-Energy, Rotation, Gravitation", 7,
            "https://ncert.nic.in/textbook.php?keph1=0-7"
        ),
        NcertBookItem(
            id = "nc_p11_2", Subject.PHYSICS, "Class 11", "Physics Part II",
            "Solids, Fluids, Thermal Properties, Thermodynamics, KTG, Oscillations, Waves", 7,
            "https://ncert.nic.in/textbook.php?keph2=0-7"
        ),
        NcertBookItem(
            id = "nc_p12_1", Subject.PHYSICS, "Class 12", "Physics Part I",
            "Electrostatics, Capacitance, Current Electricity, Magnetism, EMI, AC, EM Waves", 8,
            "https://ncert.nic.in/textbook.php?leph1=0-8"
        ),
        NcertBookItem(
            id = "nc_p12_2", Subject.PHYSICS, "Class 12", "Physics Part II",
            "Ray Optics, Wave Optics, Dual Nature, Atoms, Nuclei, Semiconductors", 6,
            "https://ncert.nic.in/textbook.php?leph2=0-6"
        ),
        NcertBookItem(
            id = "nc_c11_1", Subject.CHEMISTRY, "Class 11", "Chemistry Part I",
            "Mole Concept, Atomic Structure, Periodicity, Bonding, Thermodynamics, Equilibrium", 6,
            "https://ncert.nic.in/textbook.php?kech1=0-6"
        ),
        NcertBookItem(
            id = "nc_c11_2", Subject.CHEMISTRY, "Class 11", "Chemistry Part II",
            "Redox Reactions, Organic Chemistry Basics (GOC), Hydrocarbons", 3,
            "https://ncert.nic.in/textbook.php?kech2=0-3"
        ),
        NcertBookItem(
            id = "nc_c12_1", Subject.CHEMISTRY, "Class 12", "Chemistry Part I",
            "Solutions, Electrochemistry, Chemical Kinetics, d- & f-Block, Coordination Compounds", 5,
            "https://ncert.nic.in/textbook.php?lech1=0-5"
        ),
        NcertBookItem(
            id = "nc_c12_2", Subject.CHEMISTRY, "Class 12", "Chemistry Part II",
            "Haloalkanes, Alcohols/Phenols, Aldehydes/Ketones, Amines, Biomolecules", 5,
            "https://ncert.nic.in/textbook.php?lech2=0-5"
        ),
        NcertBookItem(
            id = "nc_m11", Subject.MATHEMATICS, "Class 11", "Mathematics Class 11",
            "Sets, Trigonometry, Complex Numbers, P&C, Binomial, Sequences, Conics, Limits, Stats", 14,
            "https://ncert.nic.in/textbook.php?kemh1=0-14"
        ),
        NcertBookItem(
            id = "nc_m12_1", Subject.MATHEMATICS, "Class 12", "Mathematics Part I",
            "Relations & Functions, ITF, Matrices, Determinants, Continuity, AOD", 6,
            "https://ncert.nic.in/textbook.php?lemh1=0-6"
        ),
        NcertBookItem(
            id = "nc_m12_2", Subject.MATHEMATICS, "Class 12", "Mathematics Part II",
            "Integrals, AOI, Differential Equations, Vectors, 3D Geometry, Probability", 7,
            "https://ncert.nic.in/textbook.php?lemh2=0-7"
        )
    )

    val mindMaps: List<MindMapTopic> = listOf(
        MindMapTopic(
            id = "mm_calc", Subject.MATHEMATICS,
            centralTitle = "Calculus",
            subtitle = "Core Framework (≈30% weightage)",
            branches = listOf(
                MindMapBranch("Limits & Continuity", listOf("L'Hôpital (0/0, ∞/∞)", "1^∞ form: e^{lim g(f−1)}", "Sandwich Theorem")),
                MindMapBranch("Differentiation", listOf("Chain & Implicit", "Rolle's / LMVT", "Maxima / Minima (f'' test)")),
                MindMapBranch("Integration", listOf("King's & Queen's", "By Parts (ILATE)", "Newton–Leibniz Rule")),
                MindMapBranch("Diff. Equations", listOf("Variable Separable", "Homogeneous (y = vx)", "Linear: IF = e^{∫P dx}"))
            )
        ),
        MindMapTopic(
            id = "mm_conics", Subject.MATHEMATICS,
            centralTitle = "Conic Sections",
            subtitle = "Parametric & Focal Relations",
            branches = listOf(
                MindMapBranch("Circle", listOf("x² + y² + 2gx + 2fy + c = 0", "r = √(g² + f² − c)", "Tangent: T = 0")),
                MindMapBranch("Parabola (y²=4ax)", listOf("Focus (a, 0), LR = 4a", "Parametric (at², 2at)", "Focal chord: t₁t₂ = −1")),
                MindMapBranch("Ellipse (e < 1)", listOf("b² = a²(1 − e²)", "PS + PS' = 2a", "LR = 2b²/a")),
                MindMapBranch("Hyperbola (e > 1)", listOf("b² = a²(e² − 1)", "|PS − PS'| = 2a", "Rect. Hyperbola: e = √2"))
            )
        ),
        MindMapTopic(
            id = "mm_elec", Subject.PHYSICS,
            centralTitle = "Electrostatics",
            subtitle = "Charges, Fields & Potential",
            branches = listOf(
                MindMapBranch("Coulomb & Field", listOf("F = kq₁q₂/r²", "Dipole axial: 2kp/r³", "Dipole eq.: kp/r³")),
                MindMapBranch("Gauss's Law", listOf("Sheet: σ/(2ε₀)", "Line: λ/(2πε₀r)", "Sphere out: kQ/r²")),
                MindMapBranch("Potential & Energy", listOf("E = −dV/dr", "U = kq₁q₂/r", "Shell inside: V = const")),
                MindMapBranch("Capacitors", listOf("C = ε₀A/d", "U = ½CV² = Q²/2C", "Dielectric: C' = KC"))
            )
        ),
        MindMapTopic(
            id = "mm_modern", Subject.PHYSICS,
            centralTitle = "Modern Physics",
            subtitle = "High-Scoring Guarantee",
            branches = listOf(
                MindMapBranch("Dual Nature", listOf("E = hc/λ", "K_max = hν − φ₀", "λ = h/√(2mE)")),
                MindMapBranch("Bohr Atom", listOf("L = nh/(2π)", "Eₙ = −13.6 Z²/n² eV", "Rydberg: 1/λ = RZ²(1/n₁²−1/n₂²)")),
                MindMapBranch("Nuclei", listOf("R = R₀ A^(1/3)", "BE = Δm × 931.5 MeV", "Fission vs Fusion")),
                MindMapBranch("Logic Gates", listOf("NAND / NOR universal", "XOR: A'B + AB'", "Zener: voltage regulator"))
            )
        ),
        MindMapTopic(
            id = "mm_org", Subject.CHEMISTRY,
            centralTitle = "Carbonyls & Amines",
            subtitle = "Key Name Reactions Map",
            branches = listOf(
                MindMapBranch("Aldehydes / Ketones", listOf("Aldol (α-H needed)", "Cannizzaro (no α-H)", "Tollens / Fehling test")),
                MindMapBranch("Reductions", listOf("Clemmensen: Zn-Hg/HCl", "Wolff–Kishner: NH₂NH₂/OH⁻", "Rosenmund: H₂/Pd-BaSO₄")),
                MindMapBranch("Amines Prep", listOf("Gabriel Phthalimide (1°)", "Hoffmann Bromamide", "Nitro → Sn/HCl")),
                MindMapBranch("Diazonium Tests", listOf("Carbylamine (1° only)", "Hinsberg (dist. 1°/2°/3°)", "Sandmeyer (CuX/HX)"))
            )
        ),
        MindMapTopic(
            id = "mm_coord", Subject.CHEMISTRY,
            centralTitle = "Coordination",
            subtitle = "CFT, Isomerism & Bonding",
            branches = listOf(
                MindMapBranch("Hybridisation", listOf("CN 4: sp³ / dsp²", "CN 6: d²sp³ (inner)", "CN 6: sp³d² (outer)")),
                MindMapBranch("CFT Splitting", listOf("Δ_t = (4/9) Δ₀", "Strong field: low spin", "Weak field: high spin")),
                MindMapBranch("Isomerism", listOf("Cis–Trans & fac–mer", "Optical: [M(AA)₃], cis-[M(AA)₂b₂]", "Linkage / Ionisation")),
                MindMapBranch("Magnetic Moment", listOf("μ = √(n(n+2)) BM", "n = 0 ⇒ Diamagnetic", "Synergic bonding in CO"))
            )
        )
    )

    val pyqs: List<PyqItem> = listOf(
        PyqItem(
            1, Subject.MATHEMATICS, "JEE Main 2025",
            "The value of ∫₀^(π/2) [sin²x / (sin x + cos x)] dx is:",
            listOf("(1/√2) logₑ(√2 + 1)", "(1/2) logₑ(√2 + 1)", "logₑ(√2 + 1)", "π / 4"),
            0,
            "Using King's property I = ∫₀^(π/2) cos²x/(sin x + cos x) dx. Adding: 2I = ∫₀^(π/2) dx/(sin x + cos x) = (1/√2) ln|tan(x/2 + π/8)|₀^(π/2) = √2 ln(√2 + 1). So I = (1/√2) ln(√2 + 1)."
        ),
        PyqItem(
            2, Subject.MATHEMATICS, "JEE Main 2024",
            "If the sum of the first n terms of a series is Sₙ = 3n² + 5n, then which term of the A.P. is 164?",
            listOf("26th", "27th", "28th", "29th"),
            1,
            "aₙ = Sₙ − Sₙ₋₁ = (3n² + 5n) − (3(n−1)² + 5(n−1)) = 6n + 2. Setting 6n + 2 = 164 ⇒ 6n = 162 ⇒ n = 27."
        ),
        PyqItem(
            3, Subject.MATHEMATICS, "JEE Main 2024",
            "Let a⃗ = 2î + ĵ − k̂ and b⃗ = î − ĵ + 2k̂. The projection of a⃗ on b⃗ is:",
            listOf("−1/√6", "1/√6", "−1/3", "2/√6"),
            0,
            "Projection of a⃗ on b⃗ = (a⃗·b⃗)/|b⃗| = (2 − 1 − 2)/√(1 + 1 + 4) = −1/√6."
        ),
        PyqItem(
            4, Subject.PHYSICS, "JEE Main 2025",
            "Two capacitors of 4 μF and 6 μF are connected in series across a 20 V battery. The energy stored in the combination is:",
            listOf("240 μJ", "480 μJ", "960 μJ", "120 μJ"),
            1,
            "C_eq = (4×6)/(4+6) = 2.4 μF. U = ½ C_eq V² = ½ × 2.4 × 400 = 480 μJ."
        ),
        PyqItem(
            5, Subject.PHYSICS, "JEE Main 2024",
            "The de Broglie wavelength of an electron accelerated from rest through a potential difference of 100 V is approximately:",
            listOf("0.123 Å", "1.227 Å", "12.27 Å", "0.61 Å"),
            1,
            "λ = 12.27 / √V Å = 12.27 / √100 = 1.227 Å."
        ),
        PyqItem(
            6, Subject.PHYSICS, "JEE Main 2024",
            "A body of mass 2 kg moves under a force F(x) = 3x² N from x = 0 to x = 2 m. If initial speed is 0, the final kinetic energy is:",
            listOf("4 J", "6 J", "8 J", "12 J"),
            2,
            "By work-energy theorem, ΔKE = W = ∫₀² 3x² dx = [x³]₀² = 8 J."
        ),
        PyqItem(
            7, Subject.CHEMISTRY, "JEE Main 2025",
            "The spin-only magnetic moment (in BM) of [Fe(CN)₆]³⁻ is closest to:",
            listOf("1.73", "2.84", "4.90", "5.92"),
            0,
            "Fe³⁺ is d⁵. CN⁻ is a strong-field ligand causing pairing → t₂g⁵ e_g⁰ (1 unpaired electron). μ = √(1×3) = 1.73 BM."
        ),
        PyqItem(
            8, Subject.CHEMISTRY, "JEE Main 2024",
            "Which of the following compounds will NOT undergo the Cannizzaro reaction with concentrated NaOH?",
            listOf("HCHO", "C₆H₅CHO", "(CH₃)₃C−CHO", "CH₃CHO"),
            3,
            "Cannizzaro requires NO α-hydrogen. CH₃CHO has 3 α-hydrogens, so it undergoes Aldol condensation instead."
        ),
        PyqItem(
            9, Subject.CHEMISTRY, "JEE Main 2024",
            "For a first-order reaction, the time required for 75% completion is how many times its half-life (t₁/₂)?",
            listOf("1.5", "2", "3", "4"),
            1,
            "After 1 half-life 50% remains; after 2 half-lives 25% remains (75% complete). Hence t₇₅% = 2 t₁/₂."
        )
    )
}
