import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;

public class Cup3x3 extends JavaPlugin implements Listener {
    private NamespacedKey expireKey, vvKey;
    private final Set<UUID> mining = new HashSet<>();

    @Override
    public void onEnable() {
        expireKey = new NamespacedKey(this, "het_han");
        vvKey = new NamespacedKey(this, "vinh_vien");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.isOp() || args.length == 0) return true;
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) return true;

        ItemStack item = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta meta = item.getItemMeta();
        if (cmd.getName().equalsIgnoreCase("givecup3x3_3ngay")) {
            meta.setDisplayName("§6§lCúp Đào 3x3 §c(Hạn 3 Ngày)");
            meta.setLore(Arrays.asList("§7Đào cùng lúc khu vực 3x3", "§eThời hạn: §f72 giờ kể từ lúc mua"));
            meta.getPersistentDataContainer().set(expireKey, PersistentDataType.LONG, System.currentTimeMillis() + 259200000L);
        } else {
            meta.setDisplayName("§6§lCúp Đào 3x3 §a§l(Vĩnh Viễn)");
            meta.setLore(Arrays.asList("§7Đào cùng lúc khu vực 3x3", "§aThời hạn: §fVĩnh viễn"));
            meta.getPersistentDataContainer().set(vvKey, PersistentDataType.INTEGER, 1);
        }
        item.setItemMeta(meta);
        target.getInventory().addItem(item);
        return true;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (mining.contains(p.getUniqueId())) return;
        ItemStack tool = p.getInventory().getItemInMainHand();
        if (tool.getType() != Material.NETHERITE_PICKAXE || !tool.hasItemMeta()) return;

        var pdc = tool.getItemMeta().getPersistentDataContainer();
        boolean isVV = pdc.has(vvKey, PersistentDataType.INTEGER);
        Long expire = pdc.get(expireKey, PersistentDataType.LONG);

        if (!isVV && expire == null) return;
        if (expire != null && System.currentTimeMillis() >= expire) {
            e.setCancelled(true);
            p.getInventory().setItemInMainHand(null);
            p.sendMessage("§c§l[!] §eCúp Đào 3x3 (3 ngày) của bạn đã hết hạn sử dụng và tự hủy!");
            p.playSound(p.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 1f);
            return;
        }

        mining.add(p.getUniqueId());
        Block center = e.getBlock();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    Block b = center.getRelative(x, y, z);
                    if (b.getType() != Material.BEDROCK && b.getType() != Material.AIR && b.getType() != Material.BARRIER) {
                        p.breakBlock(b);
                    }
                }
            }
        }
        mining.remove(p.getUniqueId());
    }
}
