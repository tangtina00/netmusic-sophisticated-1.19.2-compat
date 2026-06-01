package net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.TranslationHelper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

import java.util.function.Consumer;
import java.util.function.IntSupplier;

public class JukeboxUpgradeItem extends UpgradeItemBase<JukeboxUpgradeItem.Wrapper> {
	public static final UpgradeGroup UPGRADE_GROUP = new UpgradeGroup("jukebox_upgrades", TranslationHelper.INSTANCE.translUpgradeGroup("jukebox_upgrades"));
	public static final UpgradeType<Wrapper> TYPE = new UpgradeType<>(Wrapper::new);
	private final IntSupplier numberOfSlots;
	private final IntSupplier slotsInRow;

	public JukeboxUpgradeItem(CreativeModeTab itemGroup, IUpgradeCountLimitConfig upgradeTypeLimitConfig) {
		this(itemGroup, upgradeTypeLimitConfig, () -> 1, () -> 1);
	}

	public JukeboxUpgradeItem(CreativeModeTab itemGroup, IUpgradeCountLimitConfig upgradeTypeLimitConfig, IntSupplier numberOfSlots, IntSupplier slotsInRow) {
		super(itemGroup, upgradeTypeLimitConfig);
		this.numberOfSlots = numberOfSlots;
		this.slotsInRow = slotsInRow;
	}

	@Override
	public UpgradeType<Wrapper> getType() {
		return TYPE;
	}

	@Override
	public UpgradeGroup getUpgradeGroup() {
		return UPGRADE_GROUP;
	}

	public int getNumberOfSlots() {
		return numberOfSlots.getAsInt();
	}

	public int getSlotsInRow() {
		return slotsInRow.getAsInt();
	}

	public static class Wrapper extends JukeboxUpgradeWrapper {
		protected Wrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
			super(storageWrapper, upgrade, upgradeSaveHandler);
		}
	}
}
