public class QuantityMeasurementApp {

    // Standalone-style enum (same file for simplicity)
    enum LengthUnit {
        FEET(1.0),
        INCH(1.0 / 12.0),
        YARD(3.0),
        CENTIMETER(0.0328084);

        private final double toFeet;

        LengthUnit(double toFeet) {
            this.toFeet = toFeet;
        }

        // Convert to base unit (feet)
        public double toBase(double value) {
            return value * toFeet;
        }

        // Convert from base unit (feet)
        public double fromBase(double valueInFeet) {
            return valueInFeet / toFeet;
        }
    }

    // Quantity class
    static class Quantity {
        private final double value;
        private final LengthUnit unit;

        public Quantity(double value, LengthUnit unit) {
            if (!Double.isFinite(value) || unit == null) {
                throw new IllegalArgumentException("Invalid input");
            }
            this.value = value;
            this.unit = unit;
        }

        public double toBase() {
            return unit.toBase(value);
        }

        public Quantity convertTo(LengthUnit targetUnit) {
            if (targetUnit == null) {
                throw new IllegalArgumentException("Invalid target unit");
            }
            double base = this.toBase();
            double result = targetUnit.fromBase(base);
            return new Quantity(result, targetUnit);
        }

        public Quantity add(Quantity other, LengthUnit targetUnit) {
            if (other == null || targetUnit == null) {
                throw new IllegalArgumentException("Invalid input");
            }
            double sumBase = this.toBase() + other.toBase();
            double result = targetUnit.fromBase(sumBase);
            return new Quantity(result, targetUnit);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;

            Quantity other = (Quantity) obj;
            return Double.compare(this.toBase(), other.toBase()) == 0;
        }

        @Override
        public String toString() {
            return "Quantity(" + value + ", " + unit + ")";
        }
    }

    public static void main(String[] args) {

        System.out.println(new Quantity(1.0, LengthUnit.FEET)
                .convertTo(LengthUnit.INCH));

        System.out.println(new Quantity(1.0, LengthUnit.FEET)
                .add(new Quantity(12.0, LengthUnit.INCH), LengthUnit.FEET));

        System.out.println(new Quantity(36.0, LengthUnit.INCH)
                .equals(new Quantity(1.0, LengthUnit.YARD)));
    }
}