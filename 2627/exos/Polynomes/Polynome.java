public class Polynome {
    ListeChainee lc;

    Polynome() {
        lc = new ListeChainee();
    }

  public String toString() {
    if (lc.getTete() == null) {
      return "rien";
    }
    String s = "";
    lc.razCourant();
    while (lc.getCourant() != lc.getQueue()) {
      s += lc.getCourant().toString() + " + ";
      lc.suivant();
    }
    s += lc.getCourant().toString();
    return s;
  }

  public void addMonome(Monome m) {
    if (lc.getTete() == null) {
      lc.ajouteTete(m);
      return;
    } else {
      if (m.getExposant() > ((Monome) lc.enQueue()).getExposant()) {
        lc.ajouteQueue(m);
        return;
      }
      lc.razCourant();
      Monome courant = (Monome) lc.enTete();
      while (m.getExposant() > courant.getExposant() && lc.getCourant().getSuivant() != null) {
        lc.suivant();
        courant = (Monome) lc.enCourant();
      }
      if (m.getExposant() == courant.getExposant()) {
        courant.setCoeff(courant.getCoeff() + m.getCoeff());
        return;
      } else {
        lc.insereCourant(m);
      }
    }
  }

  public int getNBMonomes() {
    if (lc.estVide()) {
      return 0;
    }
    int i = 1;
    lc.razCourant();
    while (lc.getCourant() != lc.getQueue()) {
      i++;
      lc.suivant();
    }
    return i;
  }

  public double valeur(double _x) {
    if (lc.estVide()) {
      return 0;
    }
    lc.razCourant();
    Monome curVal = (Monome) lc.enCourant();
    double val = 0;
    while (lc.getCourant().getSuivant() != null) {
      val += curVal.valeur(_x);
      lc.suivant();
      curVal = (Monome) lc.enCourant();
    }
    val += curVal.valeur(_x);
    return val;
  }

  public Polynome derive() {
     if (lc.estVide()) {
      return this;
    }
    lc.razCourant();
    Monome curVal = (Monome) lc.enCourant();
    Polynome val = new Polynome();
    while (lc.getCourant().getSuivant() != null) {
      val.addMonome(curVal.derive());
      lc.suivant();
      curVal = (Monome) lc.enCourant();
    }
    val.addMonome(curVal.derive());
    return val;
  }

  public void nettoie() {
    lc.razCourant();
    while (lc.getCourant() != null) {
      Monome m = (Monome) lc.enCourant();
      Cellule suivante = lc.getCourant().getSuivant();
      if (m.getCoeff() == 0) {
        lc.retireCourant();
      }
      lc.setCourant(suivante);
    }
  }

  public Polynome addPolynome(Polynome p) {
    Polynome pol = new Polynome();
    p.lc.razCourant();
    while (p.lc.getCourant() != null) {
      pol.addMonome(new Monome((Monome) p.lc.enCourant()));
      p.lc.suivant();
    }
    this.lc.razCourant();
    while (this.lc.getCourant() != null) {
      pol.addMonome(new Monome((Monome) this.lc.enCourant()));
      this.lc.suivant();
    }
    return pol;
  }

  public Polynome multPolynome(Polynome p) {
    Polynome polRet = new Polynome();
    this.lc.razCourant();
    while (this.lc.getCourant() != null) {
      Monome thisCur = (Monome) this.lc.enCourant();
      Cellule suivante = this.lc.getCourant().getSuivant();
      p.lc.razCourant();
      while (p.lc.getCourant() != null) {
        Monome pCur = (Monome) p.lc.enCourant();
        polRet.addMonome(thisCur.multMonome(pCur));
        p.lc.suivant();
      }
      this.lc.setCourant(suivante);
    }
    return polRet;
  }
}
