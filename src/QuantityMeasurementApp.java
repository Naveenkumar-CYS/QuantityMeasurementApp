public class QuantityMeasurementApp {

    interface IMeasurable {
        double toBase(double value);
        double fromBase(double baseValue);
        String getUnitName();
    }

    enum LengthUnit implements IMeasurable {
        FEET(1.0), INCH(1.0 / 12.0), YARD(3.0), CENTIMETER(0.0328084);

        private final double factor;

        LengthUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    enum WeightUnit implements IMeasurable {
        KILOGRAM(1.0), GRAM(0.001), POUND(0.453592);

        private final double factor;

        WeightUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    enum VolumeUnit implements IMeasurable {
        LITRE(1.0), MILLILITRE(0.001), GALLON(3.78541);

        private final double factor;

        VolumeUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    static class Quantity<U extends IMeasurable> {
        private final double value;
        private final U unit;

        public Quantity(double value, U unit) {
            if (!Double.isFinite(value) || unit == null)
                throw new IllegalArgumentException("Invalid input");
            this.value = value;
            this.unit = unit;
        }

        private double toBase() {
            return unit.toBase(value);
        }

        public Quantity<U> add(Quantity<U> other, U target) {
            double sum = this.toBase() + other.toBase();
            return new Quantity<>(target.fromBase(sum), target);
        }

        // ✅ UC12 Subtraction
        public Quantity<U> subtract(Quantity<U> other) {
            return subtract(other, this.unit);
        }

        public Quantity<U> subtract(Quantity<U> other, U target) {
            if (other == null || target == null)
                throw new IllegalArgumentException("Invalid input");

            if (this.unit.getClass() != other.unit.getClass())
                throw new IllegalArgumentException("Different categories");

            double result = this.toBase() - other.toBase();
            return new Quantity<>(target.fromBase(result), target);
        }

        // ✅ UC12 Division
        public double divide(Quantity<U> other) {
            if (other == null)
                throw new IllegalArgumentException("Invalid input");

            if (this.unit.getClass() != other.unit.getClass())
                throw new IllegalArgumentException("Different categories");

            double divisor = other.toBase();
            if (divisor == 0)
                throw new ArithmeticException("Division by zero");

            return this.toBase() / divisor;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;

            Quantity<?> other = (Quantity<?>) obj;

            if (this.unit.getClass() != other.unit.getClass())
                return false;

            return Double.compare(this.toBase(), other.toBase()) == 0;
        }

        @Override
        public String toString() {
            return "Quantity(" + value + ", " + unit.getUnitName() + ")";
        }
    }

    public static void main(String[] args) {

        // Subtraction
        System.out.println(new Quantity<>(10.0, LengthUnit.FEET)
                .subtract(new Quantity<>(6.0, LengthUnit.INCH)));

        System.out.println(new Quantity<>(5.0, VolumeUnit.LITRE)
                .subtract(new Quantity<>(500.0, VolumeUnit.MILLILITRE)));

        // Division
        System.out.println(new Quantity<>(10.0, LengthUnit.FEET)
                .divide(new Quantity<>(2.0, LengthUnit.FEET)));

        System.out.println(new Quantity<>(1000.0, WeightUnit.GRAM)
                .divide(new Quantity<>(1.0, WeightUnit.KILOGRAM)));
    }
}