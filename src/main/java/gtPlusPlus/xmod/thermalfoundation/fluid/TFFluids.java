package gtPlusPlus.xmod.thermalfoundation.fluid;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public class TFFluids {

    public static Fluid fluidPyrotheum;
    public static Fluid fluidCryotheum;
    public static Fluid fluidEnder;

    public static void preInit() {
        fluidPyrotheum = ensureFluid("pyrotheum", "Blazing Pyrotheum", 4000, 3000);
        fluidCryotheum = ensureFluid("cryotheum", "Gelid Cryotheum", 5, 3000);
        // Resonant Ender is normally from Thermal Foundation / dreamcraft; provide a fallback for IIS.
        fluidEnder = ensureFluid("ender", "Resonant Ender", 200, 3000);
    }

    private static Fluid ensureFluid(String name, String localized, int temperature, int luminosity) {
        Fluid existing = FluidRegistry.getFluid(name);
        if (existing != null) {
            return existing;
        }
        Fluid created = new Fluid(name).setUnlocalizedName(name)
            .setTemperature(temperature)
            .setLuminosity(luminosity)
            .setDensity(1000)
            .setViscosity(1000);
        if (!FluidRegistry.registerFluid(created)) {
            return FluidRegistry.getFluid(name);
        }
        return created;
    }

    public static void init() {}

    public static void postInit() {}
}
