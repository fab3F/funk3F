package net.fab3F.bot.commands.music;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.GuildMusicHandler;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.music.VoiceHelper;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;
import org.slf4j.LoggerFactory;

import java.util.List;

public class VolumeMusicCmd extends ServerMusicCommand {
    public VolumeMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    public boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // VC check
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), false)) {
            return false;
        }

        GuildMusicHandler handler = this.musicHandler.getGuildMusicHandlerIfPresent(guild.getIdLong());
        if (handler == null) {
            LoggerFactory.getLogger(VolumeMusicCmd.class).info("Volume-Command cancelled, Bot was in Channel but there was no GuildMusicHandler assigned!");
            e.reply("Es ist ein interner Fehler aufgetreten.").setEphemeral(true).queue();
            return true;
        }

        if (optionContext.getOptional("value") == null) {
            e.reply("Die aktuelle Lautstärke beträgt " + handler.getVolume() + "%.").queue();
            return true;
        }
        OptionMapping value = optionContext.getOptional("value");
        assert value != null;

        int newVolume = Math.min(Math.max(value.getAsInt(), 0), 100);

        handler.setVolume(newVolume);

        e.reply("Die Lautstärke wurde zu " + newVolume + "% geändert. Maximalwert: 100%. Falls die Lautstärkenormalisierung verwendet wird, ändert sich die Lautstärke beim nächsten Song wieder.").queue();
        return true;
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_NORMAL;
    }

    @Override
    public String getFurtherUsage() {
        return "Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden.\n" +
                "Der Wert muss zwischen 0 und 100 liegen.";
    }

    @Override
    public @NonNull String getDescription() {
        return "Ändere oder erhalte allgemeine Lautstärke des Bots";
    }

    @Override
    public @NonNull List<Option> getOptions() {
        return List.of(new Option(OptionType.INTEGER, "value", "Wert zwischen 0 und 100 (Prozent)", false));
    }
}
