public class QuantityMeasurementApp {

    // Interface
    interface IMeasurable {
        double toBase(double value);
        double fromBase(double baseValue);
        String getUnitName();
    }

    // Length
    enum LengthUnit implements IMeasurable {
        FEET(1.0), INCH(1.0 / 12.0), YARD(3.0), CENTIMETER(0.0328084);

        private final double factor;

        LengthUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    // Weight
    enum WeightUnit implements IMeasurable {
        KILOGRAM(1.0), GRAM(0.001), POUND(0.453592);

        private final double factor;

        WeightUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    // ✅ NEW: Volume
    enum VolumeUnit implements IMeasurable {
        LITRE(1.0),
        MILLILITRE(0.001),
        GALLON(3.78541);

        private final double factor;

        VolumeUnit(double factor) { this.factor = factor; }

        public double toBase(double value) { return value * factor; }
        public double fromBase(double baseValue) { return baseValue / factor; }
        public String getUnitName() { return name(); }
    }

    // Generic Quantity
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

        public Quantity<U> convertTo(U target) {
            double base = toBase();
            return new Quantity<>(target.fromBase(base), target);
        }

        public Quantity<U> add(Quantity<U> other) {
            return add(other, this.unit);
        }

        public Quantity<U> add(Quantity<U> other, U target) {
            double sum = this.toBase() + other.toBase();
            return new Quantity<>(target.fromBase(sum), target);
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

    // MAIN
    public static void main(String[] args) {

        // Volume Equality
        System.out.println(new Quantity<>(1.0, VolumeUnit.LITRE)
                .equals(new Quantity<>(1000.0, VolumeUnit.MILLILITRE)));

        // Conversion
        System.out.println(new Quantity<>(1.0, VolumeUnit.LITRE)
                .convertTo(VolumeUnit.GALLON));

        // Addition
        System.out.println(new Quantity<>(1.0, VolumeUnit.LITRE)
                .add(new Quantity<>(1000.0, VolumeUnit.MILLILITRE)));

        System.out.println(new Quantity<>(1.0, VolumeUnit.LITRE)
                .add(new Quantity<>(1.0, VolumeUnit.GALLON), VolumeUnit.MILLILITRE));
    }
}