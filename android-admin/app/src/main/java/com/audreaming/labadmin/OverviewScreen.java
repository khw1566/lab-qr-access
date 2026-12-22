package com.audreaming.labadmin;

import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class OverviewScreen extends Screen {
    public OverviewScreen(MainActivity a) { super(a); }

    @Override public String title() { return "현황"; }

    @Override
    public void load() {
        int seq = a.beginLoad();
        Ui.async(a, () -> api.get("/api/admin/overview"), o -> { if (a.isLatest(seq)) a.render(build(o)); }, a.loadError(seq));
    }

    private View build(JSONObject o) {
        LinearLayout root = page("현황", Fmt.dt(Fmt.ms(o, "server_time")) + " 기준");
        if (o.optBoolean("lockdown")) {
            View b = Ui.banner(a, "긴급 잠금이 켜져 있어 학생 QR이 모두 거부됩니다. 기능 설정에서 해제하세요.", true);
            b.setOnClickListener(v -> a.show("features"));
            Ui.add(root, b, 14);
        }

        LinearLayout c = Ui.card(a);
        c.setPadding(Ui.dp(a, 14), 0, Ui.dp(a, 14), 0);
        c.addView(stat("승인 대기 신청", o.optInt("pending_reservations") + "건", o.optInt("pending_reservations") > 0, "requests"));
        c.addView(Ui.divider(a));
        c.addView(stat("승인 대기 계정", o.optInt("pending_users") + "명", o.optInt("pending_users") > 0, "users"));
        c.addView(Ui.divider(a));
        c.addView(stat("특별 출입 대기", o.optInt("pending_special") + "건", o.optInt("pending_special") > 0, "special"));
        c.addView(Ui.divider(a));
        c.addView(stat("지금 이용 중", o.optInt("active_now") + "건", false, null));
        c.addView(Ui.divider(a));
        int denied = o.optInt("denied_today");
        c.addView(stat("오늘 출입", o.optInt("granted_today") + "회" + (denied > 0 ? ", 거부 " + denied + "회" : ""), false, "logs"));
        Ui.add(root, c, 14);

        root.addView(Ui.groupTitle(a, "출입 단말"));
        JSONArray devs = o.optJSONArray("devices");
        if (devs == null || devs.length() == 0) {
            View e = Ui.empty(a, "등록된 출입 단말이 없습니다. 출입 단말 화면에서 등록하세요.");
            e.setOnClickListener(v -> a.show("devices"));
            root.addView(e);
        } else {
            for (int i = 0; i < devs.length(); i++) {
                JSONObject d = devs.optJSONObject(i);
                Ui.add(root, deviceCard(d), i == 0 ? 0 : 10);
            }
        }
        return root;
    }

    private View deviceCard(JSONObject d) {
        LinearLayout c = Ui.card(a);
        LinearLayout head = Ui.hbox(a);
        LinearLayout name = Ui.vbox(a);
        name.addView(Ui.bold(a, d.optString("name"), 16));
        name.addView(Ui.small(a, d.optString("room_name")));
        head.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        boolean online = d.optBoolean("online");
        head.addView(Ui.state(a, online ? "연결됨" : "연결 끊김", online ? Ui.OK : Ui.MUTED));
        c.addView(head);
        long seen = Fmt.ms(d, "last_seen_at");
        Ui.add(c, Ui.small(a, seen > 0 ? "마지막 신호 " + Fmt.ago(seen) : "아직 연결된 적 없음"), 4);
        FlowLayout f = Ui.flow(a);
        int id = d.optInt("id");
        String n = d.optString("name");
        Button open = Ui.smallButton(a, "원격 열기", Ui.PRIMARY, null);
        open.setOnClickListener(v -> DeviceActions.remoteOpen(a, id, n, open));
        f.addView(open);
        Button live = Ui.smallButton(a, "실시간 보기", Ui.SECONDARY, v -> DeviceActions.liveView(a, id, n));
        if (!a.adminSettings.optBoolean("live_view", true)) live.setEnabled(false);
        f.addView(live);
        Ui.add(c, f, 10);
        return c;
    }

    /** 현황 한 줄: 왼쪽 항목 이름, 오른쪽 값. 누르면 해당 화면으로 간다. */
    private View stat(String label, String value, boolean attn, String target) {
        LinearLayout row = Ui.hbox(a);
        row.setMinimumHeight(Ui.dp(a, 48));
        row.addView(Ui.text(a, label, 15, Ui.FG), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView v = Ui.num(a, value, 17, attn ? Ui.WARN : Ui.FG);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        row.addView(v);
        if (target != null) row.setOnClickListener(x -> a.show(target));
        return row;
    }
}
