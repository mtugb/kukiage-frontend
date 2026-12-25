// TODO: 書き直す。現状=AI-GENERATED
package com.kukiage.client.client.screens;

import static com.kukiage.client.KukiageClientMod.LOGGER;

import com.kukiage.client.client.ServerListScreen;
import com.kukiage.client.client.network.BackendClient;
import com.kukiage.client.client.network.BackendException;
import com.kukiage.client.client.network.HelperSession;
import com.kukiage.client.client.network.MemberInfo;
import com.kukiage.client.client.network.ServerInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * ServerControlPanelScreen <br>
 * メンバーの一覧と追加、サーバーの削除をする画面。<br>
 * 配置はLinearLayoutに任せているので、座標は自分で計算しない
 */
public class ServerControlPanelScreen extends Screen {
	private static final int WIDTH = 240;
	private static final int ROW_HEIGHT = 12;
	private static final int MAX_ROWS = 6;

	private final ServerInfo serverInfo;
	private final boolean isOwner;

	// 通信の結果。別スレッドで書いて、毎フレーム読むだけ
	private volatile MemberInfo[] members = new MemberInfo[] {};
	private volatile String message = "";

	// ここから下は描画スレッドだけが触る
	private String nameValue = "";
	private boolean busy = false;
	private boolean confirmingDelete = false;
	private Button addButton;
	private Button deleteButton;
	private SpacerElement titleArea, memberArea, messageArea;

	public ServerControlPanelScreen(ServerInfo serverInfo) {
		super(Component.literal("「" + serverInfo.Name + "」の管理"));
		this.serverInfo = serverInfo;
		this.isOwner = Minecraft.getInstance().getUser().getProfileId().toString().equals(serverInfo.OwnerID);
		if (!isOwner)
			message = "追加と削除ができるのはオーナーだけです";
		runInBackground(() -> members = BackendClient.getInstance().fetchMembers(serverInfo.ID));
	}

	@Override
	protected void init() {
		var nameInput = new EditBox(this.font, 0, 0, WIDTH - 64, 20, Component.literal("友達のMinecraft名"));
		nameInput.setMaxLength(16); // Minecraftの名前は16文字まで
		nameInput.setHint(Component.literal("友達のMinecraft名"));
		nameInput.setValue(nameValue);
		nameInput.setResponder(text -> {
			nameValue = text;
			updateButtons();
		});
		nameInput.setEditable(isOwner);

		addButton = Button.builder(Component.literal("追加"), b -> addMember()).size(60, 20).build();
		deleteButton = Button.builder(Component.empty(), b -> deleteServer()).size(100, 20).build();
		var backButton = Button.builder(Component.literal("戻る"), b -> onClose()).size(60, 20).build();

		// 上から順に積む。SpacerElementは「あとで自分で描く場所」の場所取り
		var root = LinearLayout.vertical().spacing(8);
		titleArea = root.addChild(new SpacerElement(WIDTH, 20));
		memberArea = root.addChild(new SpacerElement(WIDTH, MAX_ROWS * ROW_HEIGHT + 8));

		var addRow = root.addChild(LinearLayout.horizontal().spacing(4));
		addRow.addChild(nameInput);
		addRow.addChild(addButton);

		messageArea = root.addChild(new SpacerElement(WIDTH, 10));

		var bottomRow = root.addChild(LinearLayout.horizontal().spacing(80));
		bottomRow.addChild(backButton);
		bottomRow.addChild(deleteButton);

		root.arrangeElements();
		FrameLayout.centerInRectangle(root, 0, 0, this.width, this.height);
		root.visitWidgets(this::addRenderableWidget);
		updateButtons();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = memberArea.getX();
		int y = memberArea.getY();
		graphics.fill(x, y, x + WIDTH, y + memberArea.getHeight(), 0xA0000000);
		graphics.outline(x, y, WIDTH, memberArea.getHeight(), 0xFF707070);

		super.extractRenderState(graphics, mouseX, mouseY, delta);

		var current = members;
		graphics.centeredText(this.font, this.title, this.width / 2, titleArea.getY(), 0xFFFFFFFF);
		graphics.text(this.font, "メンバー (" + current.length + "人)", x, y - 11, 0xFFA0A0A0);

		// 入りきらないときは、最後の行を「ほかn人」にする
		int shown = current.length <= MAX_ROWS ? current.length : MAX_ROWS - 1;
		int rowY = y + 6;
		for (int i = 0; i < shown; i++) {
			graphics.text(this.font, current[i].Account.Username, x + 6, rowY, 0xFFFFFFFF);
			if (current[i].AccountID.equals(serverInfo.OwnerID)) {
				String label = "オーナー";
				graphics.text(this.font, label, x + WIDTH - 6 - this.font.width(label), rowY, 0xFFFFD700);
			}
			rowY += ROW_HEIGHT;
		}
		if (shown < current.length)
			graphics.text(this.font, "ほか" + (current.length - shown) + "人", x + 6, rowY, 0xFFA0A0A0);

		graphics.centeredText(this.font, message, this.width / 2, messageArea.getY(), 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().setScreenAndShow(new ServerListScreen(Component.literal("サーバー一覧画面")));
	}

	private void addMember() {
		String name = nameValue.trim();
		confirmingDelete = false;
		message = name + " を追加中...";
		runInBackground(() -> {
			var client = BackendClient.getInstance();
			client.addMember(serverInfo.ID, name);
			message = name + " を追加しました";
			members = client.fetchMembers(serverInfo.ID);
		});
	}

	private void deleteServer() {
		if (serverInfo.ID.equals(HelperSession.getServerId())) {
			message = "起動中のサーバーは削除できません";
			return;
		}
		// 1回目は確認だけ。ワールドも消えて元に戻せないため
		if (!confirmingDelete) {
			confirmingDelete = true;
			message = "ワールドも消えます。もう一度押すと削除します";
			updateButtons();
			return;
		}
		confirmingDelete = false;
		message = "削除中...";
		runInBackground(() -> {
			BackendClient.getInstance().deleteServer(serverInfo.ID);
			Minecraft.getInstance().execute(this::onClose);
		});
	}

	private void updateButtons() {
		if (addButton == null)
			return; // まだinitされていない
		String name = nameValue.trim();
		addButton.active = isOwner && !busy && !name.isEmpty();
		deleteButton.active = isOwner && !busy;
		deleteButton.setMessage(Component.literal(confirmingDelete ? "本当に削除？" : "サーバーを削除"));
	}

	private interface BackendTask {
		void run() throws BackendException, InterruptedException;
	}

	/** 通信を別スレッドで行う。終わるまでボタンは押せない */
	private void runInBackground(BackendTask task) {
		busy = true;
		updateButtons();
		var thread = new Thread(() -> {
			try {
				task.run();
			} catch (BackendException e) {
				LOGGER.warn("サーバー管理の通信に失敗", e);
				message = toUserMessage(e);
			} catch (InterruptedException _) {
				message = "処理が中断されました";
			} finally {
				Minecraft.getInstance().execute(() -> {
					busy = false;
					updateButtons();
				});
			}
		});
		thread.setDaemon(true);
		thread.start();
	}

	private static String toUserMessage(BackendException e) {
		if (e.getMessage().contains("server.account_not_found"))
			return "見つかりません。相手に一度server managerを押してもらってね";
		if (e.backendExceptionType == BackendException.ExceptionType.OTHER_REQUEST_EXCEPTION)
			return "失敗しました(すでに追加済みかも)";
		return e.getMessage();
	}
}
