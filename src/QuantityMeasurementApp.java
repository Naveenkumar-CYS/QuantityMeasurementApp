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

        // 🔹 Enum for operations
        private enum ArithmeticOperation {
            ADD { double apply(double a, double b) { return a + b; } },
            SUBTRACT { double apply(double a, double b) { return a - b; } },
            DIVIDE {
                double apply(double a, double b) {
                    if (b == 0) throw new ArithmeticException("Division by zero");
                    return a / b;
                }
            };

            abstract double apply(double a, double b);
        }

        // 🔹 Central validation
        private void validate(Quantity<U> other, U target, boolean needTarget) {
            if (other == null)
                throw new IllegalArgumentException("Null operand");

            if (!Double.isFinite(this.value) || !Double.isFinite(other.value))
                throw new IllegalArgumentException("Invalid number");

            if (this.unit.getClass() != other.unit.getClass())
                throw new IllegalArgumentException("Different categories");

            if (needTarget && target == null)
                throw new IllegalArgumentException("Target unit required");
        }

        // 🔹 Core helper (DRY)
        private double performBaseArithmetic(Quantity<U> other, ArithmeticOperation op) {
            double a = this.toBase();
            double b = other.toBase();
            return op.apply(a, b);
        }

        private double round(double val) {
            return Math.round(val * 100.0) / 100.0;
        }

        // ---------- ADD ----------
        public Quantity<U> add(Quantity<U> other) {
            return add(other, this.unit);
        }

        public Quantity<U> add(Quantity<U> other, U target) {
            validate(other, target, true);
            double result = performBaseArithmetic(other, ArithmeticOperation.ADD);
            return new Quantity<>(round(target.fromBase(result)), target);
        }

        // ---------- SUBTRACT ----------
        public Quantity<U> subtract(Quantity<U> other) {
            return subtract(other, this.unit);
        }

        public Quantity<U> subtract(Quantity<U> other, U target) {
            validate(other, target, true);
            double result = performBaseArithmetic(other, ArithmeticOperation.SUBTRACT);
            return new Quantity<>(round(target.fromBase(result)), target);
        }

        // ---------- DIVIDE ----------
        public double divide(Quantity<U> other) {
            validate(other, null, false);
            return performBaseArithmetic(other, ArithmeticOperation.DIVIDE);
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

        System.out.println(new Quantity<>(1.0, LengthUnit.FEET)
                .add(new Quantity<>(12.0, LengthUnit.INCH)));

        System.out.println(new Quantity<>(10.0, LengthUnit.FEET)
                .subtract(new Quantity<>(6.0, LengthUnit.INCH)));

        System.out.println(new Quantity<>(10.0, LengthUnit.FEET)
                .divide(new Quantity<>(2.0, LengthUnit.FEET)));
    }
}