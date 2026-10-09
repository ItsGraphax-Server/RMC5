package de.itsgraphax.rmc5.commands;

import de.itsgraphax.rmc5.misc.Utils;
import net.strokkur.commands.Command;
import net.strokkur.commands.Executes;
import net.strokkur.commands.paper.Executor;
import org.bukkit.entity.Player;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

@Command("pay")
public class Pay {
    @Executes
    void pay(@Executor Player from, Player to, int amount, int verify) {
        int creditsFrom = rmc.pdc.getCredits(from);

        if (from == to) {
            from.sendMessage(Utils.sourcePrefix("misc/credit", "<red>",
                    rmc.rt.translatable("command.pay.noSelfPay")));
        }
        if (creditsFrom < amount) {
            from.sendMessage(Utils.sourcePrefix("misc/credit", "<red>",
                    rmc.rt.translatable("command.pay.notEnoughCredits")));
            return;
        }
        if (creditsFrom != verify) {
            from.sendMessage(Utils.sourcePrefix("misc/credit", "<red>",
                    rmc.rt.translatable("command.pay.wrongVerify")));
            return;
        }

        int creditsTo = rmc.pdc.getCredits(to);

        rmc.pdc.setCredits(from, creditsFrom - amount);
        rmc.pdc.setCredits(to, creditsTo + amount);

        from.sendMessage(Utils.sourcePrefix("misc/credit", "",
                rmc.rt.translatable("command.pay.paid", to.getName(), String.valueOf(amount))));
        to.sendMessage(Utils.sourcePrefix("misc/credit", "",
                rmc.rt.translatable("command.pay.received", String.valueOf(amount), from.getName())));
    }
}
