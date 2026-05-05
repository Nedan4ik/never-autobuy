package ru.nedan.neverbuy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.util.List;

public class Utils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static int getPrice(ItemStack stack) {
        List<Text> itemTooltip = stack.getTooltip(mc.player, TooltipContext.Default.ADVANCED);

        for (Text line : itemTooltip) {
            try {
                Text next = itemTooltip.get(itemTooltip.indexOf(line) + 1);
                if (line.getString().contains("$ Ценa $") && (next.getString().startsWith("⚕") || next.getString().contains("Цена за 1 шт."))) {
                    String part = line.getString().replace("$ Ценa $", "").replaceAll("\\$", "").replaceAll(" ", "").replaceAll(",", "");
                    return Integer.parseInt(part);
                }
            } catch (Exception ignored) {
            }
        }

        return -1;
    }

    public static String getSeller(ItemStack stack) {
        List<Text> itemTooltip = stack.getTooltip(mc.player, TooltipContext.Default.ADVANCED);

        for (Text line : itemTooltip) {
            try {
                if (line.getString().contains("⚕ Прoдaвeц: ")) {
                    return line.getString().replace("⚕ Прoдaвeц: ", "").replaceAll("\\$", "").replaceAll(" ", "");
                }
            } catch (Exception ignored) {
            }
        }

        return "a";
    }

}
