package gregtech.common.iis;

import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.render.TextureFactory;

/** Single-block IIS machines use the current tank, automation and recipe processing APIs. */
public class MTEIISMachine extends MTEBasicMachine {

    protected final RecipeMap<?> recipes;

    public MTEIISMachine(int id, String name, String localName, int tier, String[] description, int inputs, int outputs,
        RecipeMap<?> recipes) {
        super(id, name, localName, tier, 1, description, inputs, outputs, overlays(name, recipes));
        this.recipes = recipes;
    }

    private static ITexture[] overlays(String name, RecipeMap<?> recipes) {
        String kind = recipes == IISRecipeMaps.ORGANIC_REPLICATOR ? "organic_replicator"
            : recipes == IISRecipeMaps.FILTER ? "filter" : name.equals("iis.well") ? "well" : null;
        if (kind != null) {
            String[] sides = { "SIDE_ACTIVE", "SIDE", "FRONT_ACTIVE", "FRONT", "TOP_ACTIVE", "TOP", "BOTTOM_ACTIVE",
                "BOTTOM" };
            ITexture[] textures = new ITexture[8];
            for (int i = 0; i < sides.length; i++) textures[i] = TextureFactory
                .of(Textures.BlockIcons.custom("gregtech", "iis/" + kind + "/OVERLAY_" + sides[i]));
            return textures;
        }
        return new ITexture[] { TextureFactory.of(Textures.BlockIcons.OVERLAY_SIDE_DISASSEMBLER_ACTIVE),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_SIDE_DISASSEMBLER),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_FRONT_DISASSEMBLER_ACTIVE),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_FRONT_DISASSEMBLER),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_TOP_DISASSEMBLER_ACTIVE),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_TOP_DISASSEMBLER),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_BOTTOM_DISASSEMBLER_ACTIVE),
            TextureFactory.of(Textures.BlockIcons.OVERLAY_BOTTOM_DISASSEMBLER) };
    }

    protected MTEIISMachine(String name, int tier, String[] description, ITexture[][][] textures, int inputs,
        int outputs, RecipeMap<?> recipes) {
        super(name, tier, 1, description, textures, inputs, outputs);
        this.recipes = recipes;
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tile) {
        return new MTEIISMachine(
            mName,
            mTier,
            mDescriptionArray,
            mTextures,
            mInputSlotCount,
            mOutputItems.length,
            recipes);
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return recipes;
    }

    @Override
    public boolean allowSelectCircuit() {
        return recipes == IISRecipeMaps.FILTER;
    }

    @Override
    public int getCapacity() {
        return 100_000;
    }
}
