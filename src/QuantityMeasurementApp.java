public class QuantityMeasurementApp {

    // Enum with conversion to base unit (feet)
    enum LengthUnit {
        FEET(1.0),
        INCH(1.0 / 12.0),
        YARD(3.0),
        CENTIMETER(0.0328084); // 1 cm ≈ 0.0328084 feet

        private final double toFeet;

        LengthUnit(double toFeet) {
            this.toFeet = toFeet;
        }

        public double toFeet(double value) {
            return value * toFeet;
        }
    }

    // Generic Quantity class
    static class Quantity {
        private final double value;
        private final LengthUnit unit;

        public Quantity(double value, LengthUnit unit) {
            this.value = value;
            this.unit = unit;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;

            Quantity other = (Quantity) obj;

            double thisInFeet = this.unit.toFeet(this.value);
            double otherInFeet = other.unit.toFeet(other.value);

            return Double.compare(thisInFeet, otherInFeet) == 0;
        }
    }

    public static void main(String[] args) {

        System.out.println(new Quantity(1.0, LengthUnit.YARD)
                .equals(new Quantity(3.0, LengthUnit.FEET)));

        System.out.println(new Quantity(1.0, LengthUnit.YARD)
                .equals(new Quantity(36.0, LengthUnit.INCH)));

        System.out.println(new Quantity(1.0, LengthUnit.CENTIMETER)
                .equals(new Quantity(0.393701, LengthUnit.INCH)));

        System.out.println(new Quantity(2.0, LengthUnit.YARD)
                .equals(new Quantity(6.0, LengthUnit.FEET)));
    }
}