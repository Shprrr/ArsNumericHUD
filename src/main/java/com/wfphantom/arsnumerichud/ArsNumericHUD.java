package com.wfphantom.arsnumerichud;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.ArsNouveauAPI;
import com.hollingsworth.arsnouveau.api.util.ManaUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@Mod(value = ArsNumericHUD.MODID)
@EventBusSubscriber(value = Dist.CLIENT, modid = ArsNumericHUD.MODID)
public class ArsNumericHUD {
    public static final String MODID = "arsnumerichud";

    /// Credits to Moonwolf287 for original implementation
    /// [...](https://github.com/Moonwolf287/ArsEnderStorage/blob/1.16.5/src/main/java/io/github/moonwolf287/ars_enderstorage/ManaTextGUI.java)
    /// Original implementation in 1.16.5
    /// Credits to WFPhantom for original implementation of Ars Numeric HUD
    /// [...](https://github.com/WFPhantom/ArsNumericHUD)
    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Opening event) {
        ArsNouveauAPI.ENABLE_DEBUG_NUMBERS = true;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (ArsNouveau.proxy.getMinecraft() == null)
            return;
        Player player = ArsNouveau.proxy.getPlayer();

        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        int cost;
        if (item instanceof com.hollingsworth.arsnouveau.common.items.Glyph glyph)
            cost = glyph.spellPart.getCastingCost();
        else if (item instanceof com.hollingsworth.arsnouveau.api.item.ICasterTool casterTool
                && casterTool.getSpellCaster(stack) instanceof com.hollingsworth.arsnouveau.api.spell.SpellCaster casterData) {
            com.hollingsworth.arsnouveau.api.spell.Spell spell = casterData.getSpell(casterData.getCurrentSlot());
            if (spell.isEmpty())
                return;
            cost = spell.getCost() - ManaUtil.getPlayerDiscounts(player, spell, stack);
            // New functionality for 1.20.5.
            // } else if (stack.get(DataComponentRegistry.REACTIVE_CASTER) instanceof
            // ReactiveCasterData reactiveCasterData) {
            // Spell casterData = reactiveCasterData.getSpell();
            // if (casterData.isEmpty()) return;
            // cost = casterData.getCost() - ManaUtil.getPlayerDiscounts(player, casterData,
            // stack);
        } else
            return;
        event.getToolTip().add(Component.literal(cost + " Mana").withStyle(ChatFormatting.AQUA));
    }
}