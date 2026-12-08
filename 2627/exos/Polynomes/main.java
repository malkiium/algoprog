public static void main(String[] args) {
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
 double val = m.valeur(0);
 System.out.println("m(0) = "+val);
 try {
 Monome mm = m.addMonome(mprime);
 }
 catch (MonomeException me) {
 me.printStackTrace();
 }
 }