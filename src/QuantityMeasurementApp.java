public class QuantityMeasurementApp {

    // ---------- LENGTH (from UC8) ----------
    enum LengthUnit {
        FEET(1.0),
        INCH(1.0 / 12.0),
        YARD(3.0),
        CENTIMETER(0.0328084);

        private final double toFeet;

        LengthUnit(double toFeet) {
            this.toFeet = toFeet;
        }

        public double toBase(double value) {
            return value * toFeet;
        }

        public double fromBase(double valueInFeet) {
            return valueInFeet / toFeet;
        }
    }

    static class Length {
        private final double value;
        private final LengthUnit unit;

        public Length(double value, LengthUnit unit) {
            if (!Double.isFinite(value) || unit == null)
                throw new IllegalArgumentException();
            this.value = value;
            this.unit = unit;
        }

        private double toBase() {
            return unit.toBase(value);
        }

        public Length convertTo(LengthUnit target) {
            double base = toBase();
            return new Length(target.fromBase(base), target);
        }

        public Length add(Length other, LengthUnit target) {
            double sum = this.toBase() + other.toBase();
            return new Length(target.fromBase(sum), target);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Length other = (Length) obj;
            return Double.compare(this.toBase(), other.toBase()) == 0;
        }
    }

    // ---------- WEIGHT (UC9) ----------
    enum WeightUnit {
        KILOGRAM(1.0),
        GRAM(0.001),
        POUND(0.453592);

        private final double toKg;

        WeightUnit(double toKg) {
            this.toKg = toKg;
        }

        public double toBase(double value) {
            return value * toKg;
        }

        public double fromBase(double valueInKg) {
            return valueInKg / toKg;
        }
    }

    static class Weight {
        private final double value;
        private final WeightUnit unit;

        public Weight(double value, WeightUnit unit) {
            if (!Double.isFinite(value) || unit == null)
                throw new IllegalArgumentException();
            this.value = value;
            this.unit = unit;
        }

        private double toBase() {
            return unit.toBase(value);
        }

        public Weight convertTo(WeightUnit target) {
            double base = toBase();
            return new Weight(target.fromBase(base), target);
        }

        public Weight add(Weight other) {
            double sum = this.toBase() + other.toBase();
            return new Weight(this.unit.fromBase(sum), this.unit);
        }

        public Weight add(Weight other, WeightUnit target) {
            double sum = this.toBase() + other.toBase();
            return new Weight(target.fromBase(sum), target);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Weight other = (Weight) obj;
            return Double.compare(this.toBase(), other.toBase()) == 0;
        }

        @Override
        public String toString() {
            return "Weight(" + value + ", " + unit + ")";
        }
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {

        // Equality
        System.out.println(new Weight(1.0, WeightUnit.KILOGRAM)
                .equals(new Weight(1000.0, WeightUnit.GRAM)));

        // Conversion
        System.out.println(new Weight(1.0, WeightUnit.KILOGRAM)
                .convertTo(WeightUnit.POUND));

        // Addition
        System.out.println(new Weight(1.0, WeightUnit.KILOGRAM)
                .add(new Weight(1000.0, WeightUnit.GRAM)));

        System.out.println(new Weight(1.0, WeightUnit.KILOGRAM)
                .add(new Weight(1000.0, WeightUnit.GRAM), WeightUnit.GRAM));
    }
}