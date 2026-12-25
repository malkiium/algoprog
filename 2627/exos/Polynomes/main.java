

static int reussis = 0;
static int echecs = 0;

interface Test {
    void run() throws Exception;
}

// Exécute un test sans interrompre les suivants.
static void test(String nom, Test t) {
    try {
        t.run();
        reussis++;
        System.out.println("[OK] " + nom);
    } catch (Exception | AssertionError e) {
        echecs++;
        System.out.println("[ECHEC] " + nom);
        System.out.println("        " + e);
    }
}

// Compare deux résultats.
static void verif(Object obtenu, Object attendu) {
    if (!java.util.Objects.equals(obtenu, attendu)) {
        throw new AssertionError(
            "Attendu : " + attendu + " | Obtenu : " + obtenu
        );
    }
}

// Compare deux doubles avec une marge d'erreur.
static void verifDouble(double obtenu, double attendu) {
    if (!(Math.abs(obtenu - attendu) <= 0.0000001)) {
        throw new AssertionError(
            "Attendu : " + attendu + " | Obtenu : " + obtenu
        );
    }
}

// Création rapide d'un polynôme.
// Les arguments sont des couples coefficient, exposant.
static Polynome poly(double... valeurs) {
    Polynome p = new Polynome();

    for (int i = 0; i < valeurs.length; i += 2) {
        p.addMonome(new Monome(
            valeurs[i], (int) valeurs[i + 1]
        ));
    }

    return p;
}

public static void main(String[] args) {

    // ========================================
    // MONOME
    // ========================================

    System.out.println("\n--- MONOME ---");

    test("Constructeur", () -> {
        Monome m = new Monome(5, 3);
        verifDouble(m.getCoeff(), 5);
        verif(m.getExposant(), 3);
    });

    test("Constructeur par copie", () -> {
        Monome m = new Monome(5, 3);
        Monome copie = new Monome(m);
        copie.setCoeff(42);
        copie.setExposant(7);

        verifDouble(m.getCoeff(), 5);
        verif(m.getExposant(), 3);
    });

    test("Coefficient negatif", () -> {
        verifDouble(new Monome(-5, 2).valeur(2), -20);
    });

    test("Coefficient nul", () -> {
        verifDouble(new Monome(0, 5).valeur(2), 0);
    });

    test("Exposant nul", () -> {
        verifDouble(new Monome(5, 0).valeur(42), 5);
    });

    test("Addition meme exposant", () -> {
        Monome m = new Monome(5, 3)
            .addMonome(new Monome(2, 3));

        verif(m.toString(), "7.0 n^3");
    });

    test("Addition exposants differents", () -> {
        try {
            new Monome(5, 3).addMonome(new Monome(2, 4));
            throw new AssertionError("Exception attendue");
        } catch (MonomeException e) {
            // Comportement attendu.
        }
    });

    test("Addition coefficients opposes", () -> {
        Monome m = new Monome(5, 3)
            .addMonome(new Monome(-5, 3));

        verifDouble(m.getCoeff(), 0);
    });

    test("Multiplication de monomes", () -> {
        Monome m = new Monome(5, 3)
            .multMonome(new Monome(2, 4));

        verif(m.toString(), "10.0 n^7");
    });

    test("Multiplication par zero", () -> {
        Monome m = new Monome(5, 3)
            .multMonome(new Monome(0, 4));

        verifDouble(m.getCoeff(), 0);
    });

    test("Multiplication de deux negatifs", () -> {
        Monome m = new Monome(-5, 3)
            .multMonome(new Monome(-2, 4));

        verif(m.toString(), "10.0 n^7");
    });

    test("Derivee d'une constante", () -> {
        verif(new Monome(5, 0).derive().toString(),
              "0.0 n^0");
    });

    test("Derivee d'un monome lineaire", () -> {
        verif(new Monome(5, 1).derive().toString(),
              "5.0 n^0");
    });

    test("Derivee classique", () -> {
        verif(new Monome(5, 3).derive().toString(),
              "15.0 n^2");
    });


    // ========================================
    // ADDMONOME ET TOSTRING
    // ========================================

    System.out.println("\n--- ADDMONOME / TOSTRING ---");

    test("Polynome vide", () -> {
        verif(poly().toString(), "rien");
    });

    test("Un seul monome", () -> {
        verif(poly(5, 3).toString(), "5.0 n^3");
    });

    test("Insertion en tete", () -> {
        verif(poly(5, 3, 2, 1).toString(),
              "2.0 n^1 + 5.0 n^3");
    });

    test("Insertion en queue", () -> {
        verif(poly(2, 1, 5, 3).toString(),
              "2.0 n^1 + 5.0 n^3");
    });

    test("Insertion au milieu", () -> {
        verif(poly(2, 1, 5, 3, 4, 2).toString(),
              "2.0 n^1 + 4.0 n^2 + 5.0 n^3");
    });

    test("Insertion dans l'ordre inverse", () -> {
        verif(poly(5, 5, 4, 4, 3, 3, 2, 2, 1, 1)
              .toString(),
              "1.0 n^1 + 2.0 n^2 + 3.0 n^3"
              + " + 4.0 n^4 + 5.0 n^5");
    });

    test("Fusion en tete", () -> {
        verif(poly(2, 1, 5, 3, 4, 1).toString(),
              "6.0 n^1 + 5.0 n^3");
    });

    test("Fusion au milieu", () -> {
        verif(poly(2, 1, 3, 2, 5, 3, 4, 2).toString(),
              "2.0 n^1 + 7.0 n^2 + 5.0 n^3");
    });

    test("Fusion en queue", () -> {
        verif(poly(2, 1, 5, 3, 4, 3).toString(),
              "2.0 n^1 + 9.0 n^3");
    });

    test("Fusion avec coefficient negatif", () -> {
        verif(poly(5, 3, -7, 3).toString(),
              "-2.0 n^3");
    });

    test("Fusion avec annulation", () -> {
        Polynome p = poly(5, 3, -5, 3);
        p.nettoie();
        verif(p.toString(), "rien");
    });


    // ========================================
    // GETNBMONOMES
    // ========================================

    System.out.println("\n--- GETNBMONOMES ---");

    test("Nombre de monomes : vide", () -> {
        verif(poly().getNBMonomes(), 0);
    });

    test("Nombre de monomes : un", () -> {
        verif(poly(2, 1).getNBMonomes(), 1);
    });

    test("Nombre de monomes : plusieurs", () -> {
        verif(poly(2, 1, 3, 2, 4, 3).getNBMonomes(), 3);
    });

    test("Nombre de monomes apres fusion", () -> {
        verif(poly(2, 1, 3, 1, 4, 1).getNBMonomes(), 1);
    });

    test("Nombre de monomes apres nettoyage", () -> {
        Polynome p = poly(2, 1, 0, 2, 4, 3);
        p.nettoie();
        verif(p.getNBMonomes(), 2);
    });


    // ========================================
    // VALEUR
    // ========================================

    System.out.println("\n--- VALEUR ---");

    test("Valeur d'un polynome vide", () -> {
        verifDouble(poly().valeur(5), 0);
    });

    test("Valeur d'un seul monome", () -> {
        verifDouble(poly(5, 2).valeur(3), 45);
    });

    test("Valeur en zero avec constante", () -> {
        verifDouble(poly(5, 0, 2, 1, 3, 2).valeur(0), 5);
    });

    test("Valeur en zero sans constante", () -> {
        verifDouble(poly(2, 1, 3, 2).valeur(0), 0);
    });

    test("Valeur en un", () -> {
        verifDouble(poly(5, 0, 2, 1, 3, 2).valeur(1), 10);
    });

    test("Valeur negative", () -> {
        verifDouble(poly(2, 1, 3, 2).valeur(-2), 8);
    });

    test("Valeur decimale", () -> {
        verifDouble(poly(2, 1, 4, 2).valeur(0.5), 2);
    });

    test("Valeur classique", () -> {
        verifDouble(poly(2, 1, 6, 2, 7, 3, 8, 5)
                    .valeur(7), 137165);
    });


    // ========================================
    // DERIVE
    // ========================================

    System.out.println("\n--- DERIVE ---");

    test("Derivee d'un polynome vide", () -> {
        verif(poly().derive().toString(), "rien");
    });

    test("Derivee d'une constante", () -> {
        Polynome p = poly(5, 0).derive();
        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Derivee lineaire", () -> {
        verif(poly(5, 1).derive().toString(),
              "5.0 n^0");
    });

    test("Derivee avec constante", () -> {
        verif(poly(5, 0, 2, 1, 3, 2).derive().toString(),
              "2.0 n^0 + 6.0 n^1");
    });

    test("Derivee avec exposants non consecutifs", () -> {
        verif(poly(2, 1, 3, 5, 4, 10).derive().toString(),
              "2.0 n^0 + 15.0 n^4 + 40.0 n^9");
    });

    test("Derivee seconde", () -> {
        verif(poly(5, 3).derive().derive().toString(),
              "30.0 n^1");
    });

    test("Derivee ne modifie pas l'original", () -> {
        Polynome p = poly(5, 3);
        Polynome d = p.derive();

        verif(p.toString(), "5.0 n^3");
        verif(d.toString(), "15.0 n^2");
    });


    // ========================================
    // NETTOIE
    // ========================================

    System.out.println("\n--- NETTOIE ---");

    test("Nettoyage d'un polynome vide", () -> {
        Polynome p = poly();
        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Nettoyage sans zero", () -> {
        Polynome p = poly(2, 1, 3, 2);
        p.nettoie();
        verif(p.toString(), "2.0 n^1 + 3.0 n^2");
    });

    test("Nettoyage d'un unique zero", () -> {
        Polynome p = poly(0, 1);
        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Zero en tete", () -> {
        Polynome p = poly(0, 1, 2, 2);
        p.nettoie();
        verif(p.toString(), "2.0 n^2");
    });

    test("Zero au milieu", () -> {
        Polynome p = poly(2, 1, 0, 2, 3, 3);
        p.nettoie();
        verif(p.toString(), "2.0 n^1 + 3.0 n^3");
    });

    test("Zero en queue", () -> {
        Polynome p = poly(2, 1, 0, 2);
        p.nettoie();
        verif(p.toString(), "2.0 n^1");
    });

    test("Zeros consecutifs en tete", () -> {
        Polynome p = poly(0, 1, 0, 2, 3, 3);
        p.nettoie();
        verif(p.toString(), "3.0 n^3");
    });

    test("Zeros consecutifs au milieu", () -> {
        Polynome p = poly(2, 1, 0, 2, 0, 3, 4, 4);
        p.nettoie();
        verif(p.toString(), "2.0 n^1 + 4.0 n^4");
    });

    test("Zeros consecutifs en queue", () -> {
        Polynome p = poly(2, 1, 0, 2, 0, 3);
        p.nettoie();
        verif(p.toString(), "2.0 n^1");
    });

    test("Tous les monomes sont nuls", () -> {
        Polynome p = poly(0, 1, 0, 2, 0, 3);
        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Alternance de zeros", () -> {
        Polynome p = poly(0, 1, 2, 2, 0, 3, 4, 4, 0, 5);
        p.nettoie();
        verif(p.toString(), "2.0 n^2 + 4.0 n^4");
    });

    test("Ajout apres nettoyage total", () -> {
        Polynome p = poly(0, 1, 0, 2);
        p.nettoie();
        p.addMonome(new Monome(5, 3));
        verif(p.toString(), "5.0 n^3");
        verif(p.getNBMonomes(), 1);
    });

    test("Deux nettoyages successifs", () -> {
        Polynome p = poly(0, 1, 2, 2, 0, 3);
        p.nettoie();
        p.nettoie();
        verif(p.toString(), "2.0 n^2");
    });


    // ========================================
    // ADDPOLYNOME
    // ========================================

    System.out.println("\n--- ADDPOLYNOME ---");

    test("Vide + vide", () -> {
        verif(poly().addPolynome(poly()).toString(),
              "rien");
    });

    test("P + vide", () -> {
        verif(poly(5, 3).addPolynome(poly()).toString(),
              "5.0 n^3");
    });

    test("Vide + P", () -> {
        verif(poly().addPolynome(poly(5, 3)).toString(),
              "5.0 n^3");
    });

    test("Addition sans exposants communs", () -> {
        verif(poly(2, 1).addPolynome(poly(3, 2))
              .toString(),
              "2.0 n^1 + 3.0 n^2");
    });

    test("Addition avec exposants communs", () -> {
        verif(poly(2, 1, 3, 2)
              .addPolynome(poly(4, 1, 5, 2)).toString(),
              "6.0 n^1 + 8.0 n^2");
    });

    test("Addition avec annulation totale", () -> {
        Polynome p = poly(2, 1, 3, 2)
            .addPolynome(poly(-2, 1, -3, 2));

        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Addition avec lui-meme", () -> {
        Polynome p = poly(2, 1, 3, 2);

        verif(p.addPolynome(p).toString(),
              "4.0 n^1 + 6.0 n^2");
    });

    test("Addition sans modification des sources", () -> {
        Polynome p = poly(2, 1, 3, 2);
        Polynome q = poly(4, 1, 5, 2);

        Polynome r = p.addPolynome(q);

        verif(p.toString(), "2.0 n^1 + 3.0 n^2");
        verif(q.toString(), "4.0 n^1 + 5.0 n^2");
        verif(r.toString(), "6.0 n^1 + 8.0 n^2");
    });

    test("Resultat independant des sources", () -> {
        Polynome p = poly(2, 1);
        Polynome q = poly(3, 2);

        Polynome r = p.addPolynome(q);
        r.addMonome(new Monome(10, 1));
        r.addMonome(new Monome(10, 2));

        verif(p.toString(), "2.0 n^1");
        verif(q.toString(), "3.0 n^2");
    });

    test("Addition avec vide : resultat independant", () -> {
        Polynome p = poly(5, 3);

        Polynome r = p.addPolynome(poly());
        r.addMonome(new Monome(10, 3));

        verif(p.toString(), "5.0 n^3");
    });

    test("Vide + P : resultat independant", () -> {
        Polynome p = poly(5, 3);

        Polynome r = poly().addPolynome(p);
        r.addMonome(new Monome(10, 3));

        verif(p.toString(), "5.0 n^3");
    });


    // ========================================
    // MULTPOLYNOME
    // ========================================

    System.out.println("\n--- MULTPOLYNOME ---");

    test("Vide * vide", () -> {
        verif(poly().multPolynome(poly()).toString(),
              "rien");
    });

    test("P * vide", () -> {
        verif(poly(5, 3).multPolynome(poly()).toString(),
              "rien");
    });

    test("Vide * P", () -> {
        verif(poly().multPolynome(poly(5, 3)).toString(),
              "rien");
    });

    test("Multiplication par un", () -> {
        verif(poly(2, 1, 3, 2)
              .multPolynome(poly(1, 0)).toString(),
              "2.0 n^1 + 3.0 n^2");
    });

    test("Multiplication par moins un", () -> {
        verif(poly(2, 1, 3, 2)
              .multPolynome(poly(-1, 0)).toString(),
              "-2.0 n^1 + -3.0 n^2");
    });

    test("Multiplication par un monome nul", () -> {
        Polynome p = poly(2, 1, 3, 2)
            .multPolynome(poly(0, 0));

        p.nettoie();
        verif(p.toString(), "rien");
    });

    test("Un monome * un monome", () -> {
        verif(poly(2, 1)
              .multPolynome(poly(3, 2)).toString(),
              "6.0 n^3");
    });

    test("Plusieurs monomes * un monome", () -> {
        verif(poly(2, 1, 3, 2)
              .multPolynome(poly(4, 3)).toString(),
              "8.0 n^4 + 12.0 n^5");
    });

    test("Un monome * plusieurs monomes", () -> {
        verif(poly(4, 3)
              .multPolynome(poly(2, 1, 3, 2)).toString(),
              "8.0 n^4 + 12.0 n^5");
    });

    test("Multiplication avec fusion", () -> {
        verif(poly(2, 1, 3, 2)
              .multPolynome(poly(4, 1, 5, 2)).toString(),
              "8.0 n^2 + 22.0 n^3 + 15.0 n^4");
    });

    test("Identite remarquable (x+1)(x-1)", () -> {
        Polynome p = poly(1, 0, 1, 1)
            .multPolynome(poly(-1, 0, 1, 1));

        p.nettoie();
        verif(p.toString(), "-1.0 n^0 + 1.0 n^2");
    });

    test("Carre avec deux objets distincts", () -> {
        verif(poly(1, 0, 1, 1)
              .multPolynome(poly(1, 0, 1, 1)).toString(),
              "1.0 n^0 + 2.0 n^1 + 1.0 n^2");
    });

    test("Multiplication par lui-meme", () -> {
        Polynome p = poly(1, 0, 1, 1);

        verif(p.multPolynome(p).toString(),
              "1.0 n^0 + 2.0 n^1 + 1.0 n^2");
    });

    test("Commutativite P*Q = Q*P", () -> {
        Polynome p = poly(2, 1, 3, 2);
        Polynome q = poly(4, 1, 5, 2);

        verif(p.multPolynome(q).toString(),
              q.multPolynome(p).toString());
    });

    test("Multiplication sans modification des sources", () -> {
        Polynome p = poly(2, 1, 3, 2);
        Polynome q = poly(4, 1, 5, 2);

        p.multPolynome(q);

        verif(p.toString(), "2.0 n^1 + 3.0 n^2");
        verif(q.toString(), "4.0 n^1 + 5.0 n^2");
    });

    test("Multiplication : resultat independant", () -> {
        Polynome p = poly(2, 1);
        Polynome q = poly(1, 0);

        Polynome r = p.multPolynome(q);
        r.addMonome(new Monome(10, 1));

        verif(p.toString(), "2.0 n^1");
        verif(q.toString(), "1.0 n^0");
    });

    test("Multiplication du main original", () -> {
        Polynome p = poly(2, 1, 6, 2, 7, 3, 8, 5);
        Polynome q = poly(42, 3, 5, 12);

        verif(p.multPolynome(q).toString(),
              "84.0 n^4 + 252.0 n^5 + 294.0 n^6"
              + " + 336.0 n^8 + 10.0 n^13"
              + " + 30.0 n^14 + 35.0 n^15 + 40.0 n^17");
    });


    // ========================================
    // PROPRIETES MATHEMATIQUES
    // ========================================

    System.out.println("\n--- PROPRIETES MATHEMATIQUES ---");

    test("Valeur de P+Q = P(x)+Q(x)", () -> {
        Polynome p = poly(2, 1, 3, 2);
        Polynome q = poly(4, 1, 5, 2);

        double attendu = p.valeur(3) + q.valeur(3);

        verifDouble(p.addPolynome(q).valeur(3), attendu);
    });

    test("Valeur de P*Q = P(x)*Q(x)", () -> {
        Polynome p = poly(2, 1, 3, 2);
        Polynome q = poly(4, 1, 5, 2);

        double attendu = p.valeur(3) * q.valeur(3);

        verifDouble(p.multPolynome(q).valeur(3), attendu);
    });

    test("Associativite de l'addition", () -> {
        Polynome p = poly(2, 1);
        Polynome q = poly(3, 1);
        Polynome r = poly(4, 2);

        verif(p.addPolynome(q).addPolynome(r).toString(),
              p.addPolynome(q.addPolynome(r)).toString());
    });

    test("Associativite de la multiplication", () -> {
        Polynome p = poly(2, 1, 1, 0);
        Polynome q = poly(3, 1, 1, 0);
        Polynome r = poly(4, 1, 1, 0);

        verif(p.multPolynome(q).multPolynome(r).toString(),
              p.multPolynome(q.multPolynome(r)).toString());
    });

    test("Distributivite P*(Q+R)", () -> {
        Polynome p = poly(2, 1);
        Polynome q = poly(3, 1);
        Polynome r = poly(4, 2);

        verif(p.multPolynome(q.addPolynome(r)).toString(),
              p.multPolynome(q)
               .addPolynome(p.multPolynome(r)).toString());
    });


    // ========================================
    // BILAN
    // ========================================

    System.out.println("\n==============================");
    System.out.println("Tests : " + (reussis + echecs));
    System.out.println("Reussis : " + reussis);
    System.out.println("Echecs : " + echecs);
    System.out.printf("Score : %.2f %%\n",
        100.0 * reussis / (reussis + echecs));
    System.out.println("==============================");
}
