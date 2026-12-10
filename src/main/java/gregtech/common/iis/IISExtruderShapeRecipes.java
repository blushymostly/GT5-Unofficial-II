package gregtech.common.iis;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;

/** Manufacturing recipes for extrusion shapes and casting molds retained from IIS 1.19.2b. */
public final class IISExtruderShapeRecipes {

    private static final long BITS = GTModHandler.RecipeBits.BUFFERED | GTModHandler.RecipeBits.NOT_REMOVABLE
        | GTModHandler.RecipeBits.REVERSIBLE;

    private IISExtruderShapeRecipes() {}

    public static void register() {
        GTModHandler.addCraftingRecipe(
            ItemList.Shape_Empty.get(1),
            BITS | GTModHandler.RecipeBits.MIRRORED,
            new Object[] { "hf", "PP", "PP", 'P', OrePrefixes.plate.get(Materials.Steel) });
        shape(ItemList.Shape_Extruder_Bolt, "x  ", " P ", "   ");
        shape(ItemList.Shape_Extruder_Cell, " x ", " P ", "   ");
        shape(ItemList.Shape_Extruder_Ingot, "  x", " P ", "   ");
        shape(ItemList.Shape_Extruder_Ring, "   ", " Px", "   ");
        shape(ItemList.Shape_Extruder_Rod, "   ", " P ", "  x");
        shape(ItemList.Shape_Extruder_Casing, "   ", " P ", "x  ");
        shape(ItemList.Shape_Extruder_Plate, "   ", "xP ", "   ");
        shape(ItemList.Shape_Extruder_Block, "P x", "   ", "   ");
        shape(ItemList.Shape_Extruder_Pipe_Small, "P  ", "  x", "   ");
        shape(ItemList.Shape_Extruder_Pipe_Large, "P  ", "   ", "  x");
        shape(ItemList.Shape_Extruder_Pipe_Medium, "P  ", "   ", " x ");
        shape(ItemList.Shape_Extruder_Sword, "  P", "   ", "  x");
        shape(ItemList.Shape_Extruder_Pickaxe, "  P", "   ", " x ");
        shape(ItemList.Shape_Extruder_Shovel, "  P", "   ", "x  ");
        shape(ItemList.Shape_Extruder_Axe, "  P", "x  ", "   ");
        shape(ItemList.Shape_Extruder_Hoe, "   ", "   ", "x P");
        shape(ItemList.Shape_Extruder_Hammer, "   ", "x  ", "  P");
        shape(ItemList.Shape_Extruder_File, "x  ", "   ", "  P");
        shape(ItemList.Shape_Extruder_Saw, " x ", "   ", "  P");
        shape(ItemList.Shape_Extruder_Gear, "x  ", "   ", "P  ");
        shape(ItemList.Shape_Extruder_Small_Gear, "   ", "x  ", "P  ");
        shape(ItemList.Shape_Extruder_Pipe_Tiny, " x ", "   ", "P  ");
        shape(ItemList.Shape_Extruder_Pipe_Huge, "  x", "   ", "P  ");
        shape(ItemList.Shape_Extruder_Bottle, "   ", "  x", "P  ");

        shape(ItemList.Shape_Mold_Credit, "h  ", " P ", "   ");
        shape(ItemList.Shape_Mold_Plate, " h ", " P ", "   ");
        shape(ItemList.Shape_Mold_Casing, "  h", " P ", "   ");
        shape(ItemList.Shape_Mold_Gear, "   ", " Ph", "   ");
        shape(ItemList.Shape_Mold_Bottle, "   ", " P ", "  h");
        shape(ItemList.Shape_Mold_Ingot, "   ", " P ", " h ");
        shape(ItemList.Shape_Mold_Ball, "   ", " P ", "h  ");
        shape(ItemList.Shape_Mold_Block, "   ", "hP ", "   ");
        shape(ItemList.Shape_Mold_Nugget, "P h", "   ", "   ");
        shape(ItemList.Shape_Mold_Bun, "P  ", "  h", "   ");
        shape(ItemList.Shape_Mold_Bread, "P  ", "   ", "  h");
        shape(ItemList.Shape_Mold_Baguette, "P  ", "   ", " h ");
        shape(ItemList.Shape_Mold_Cylinder, "  P", "   ", "  h");
        shape(ItemList.Shape_Mold_Anvil, "  P", "   ", " h ");
        shape(ItemList.Shape_Mold_Name, "  P", "   ", "h  ");
        shape(ItemList.Shape_Mold_Arrow, "  P", "h  ", "   ");
        shape(ItemList.Shape_Mold_Gear_Small, "   ", "   ", "h P");
    }

    private static void shape(ItemList output, String top, String middle, String bottom) {
        GTModHandler
            .addCraftingRecipe(output.get(1), BITS, new Object[] { top, middle, bottom, 'P', ItemList.Shape_Empty });
    }
}
