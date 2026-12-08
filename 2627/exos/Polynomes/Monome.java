import java.util.Scanner;
/**
 * Classe Monome
 * @author dominique
 */

public class Monome {

    protected double coeff;
    protected int exposant;

    public Monome() {
        Scanner sc = new Scanner(System.in);
	System.out.print("Coefficient du monome : ");
	coeff = sc.nextDouble();
	System.out.print("Exposant du monome : ");
	do {
	    exposant = sc.nextInt();
	    if (exposant < 0) {
		System.out.println("L'exposant doit etre positif.");
	    }
	} while(exposant<0);
    }

    public Monome(double _coeff, int _exposant) {
	coeff = _coeff;
	try {
	    exposant = _exposant;
	    if (exposant < 0) {
		throw new MonomeException("l'exposant du monome doit etre positif");
	    }
	}
	catch (MonomeException me) {
	    me.printStackTrace();
	    System.out.println("exposant = -exposant");
	    exposant = -exposant;
	}
    }

    public Monome(Monome _m) {
	coeff = _m.coeff;
	exposant = _m.exposant;
    }

    public double getCoeff() {
	return coeff;
    }

    public int getExposant() {
	return exposant;
    }

    public void setCoeff(double _coeff) {
	coeff = _coeff ;
    }

    public void setExposant(int _exposant) {
	exposant = _exposant ;
    }

    public String toString() {
	return String.valueOf(coeff)+" n^"+String.valueOf(exposant);
    }

    public double valeur(double _n) {
	return coeff*Math.pow(_n,exposant);
    }

    public Monome derive() {
	if (exposant > 0) {
	    return new Monome(coeff*exposant,exposant-1);    
	}
	else {
	    return new Monome(0,0);    
	}
    }

    public Monome addMonome(Monome _m) throws MonomeException {

	if (_m.exposant != exposant) {
	    throw new MonomeException("addition de monomes d'exposants differents");
	}
	else {
	    return new Monome(coeff+_m.coeff, exposant);
	}
    }

    public Monome multMonome(Monome _m) {
	return new Monome(coeff*_m.coeff, exposant+_m.exposant);
    }

     public static void main(String args[]) {

	Monome m;

	if (args.length == 2) {
	    m = new Monome(Double.parseDouble(args[0]),Integer.parseInt(args[1]));
	}
	else {
	    m = new Monome();
	}

	System.out.println("m : "+m);
	System.out.println("m : (coeff : "+m.getCoeff()+", expo : "+m.getExposant()+")");

	m.setCoeff(2.123);
	m.setExposant(3);
	System.out.println("m : "+m);
	Monome mprime = m.derive();
	System.out.println("m' : "+mprime);

	double val = m.valeur(2);

	System.out.println("m(2) = "+val);

	try {
	    Monome mm = m.addMonome(mprime);
	}
	catch (MonomeException me) {
	    me.printStackTrace();
	}

    }

}
