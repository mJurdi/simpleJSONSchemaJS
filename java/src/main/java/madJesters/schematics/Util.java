package madJesters.schematics;

public class Util {


    public static boolean isInteger(double val){
        return notNaNOrInfinity(val) && ((val % 1) == 0);
    }

    public static boolean notNaNOrInfinity(double d) {
        return !(Double.isNaN(d) || Double.isInfinite(d));
    }

}
