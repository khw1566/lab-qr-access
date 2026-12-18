package com.audreaming.labadmin;

import android.view.View;
import android.widget.LinearLayout;

import org.json.JSONArray;
import org.json.JSONObject;

public class RequestsScreen extends Screen {
    private String filter = "pending";

    public RequestsScreen(MainActivity a) { super(a); }

    @Override public String title() { return "이용 신청 승인"; }

    @Override
    public void load() {
        int seq = a.beginLoad();
        String f = filter;
        Ui.async(a, () -> api.get("/api/admin/reservations?status=" + f), o -> { if (a.isLatest(seq)) a.render(build(o)); }, a.loadError(seq));
    }

    private View build(JSONObject o) {
        LinearLayout root = page("이용 신청 승인", "승인하면 학생 화면에 출입 QR이 열립니다.");
        Ui.add(root, segment(new String[][]{{"pending", "승인 대기"}, {"approved", "승인됨"}, {"rejected", "반려"}}, filter,
                k -> { filter = k; a.show("requests"); }), 12);
        JSONArray list = o.optJSONArray("reservations");
        if (list == null || list.length() == 0) { Ui.add(root, Ui.empty(a, "해당하는 신청이 없습니다."), 14); return root; }
        for (int i = 0; i < list.length(); i++) Ui.add(root, item(list.optJSONObject(i)), i == 0 ? 14 : 10);
        return root;
    }

    private View item(JSONObject r) {
        LinearLayout c = Ui.card(a);
        c.addView(nameLine(r.optString("name"), r.optString("student_no")));
        String pt = Fmt.PT.containsKey(r.optString("printer_type")) ? " · " + Fmt.PT.get(r.optString("printer_type")) : "";
        Ui.add(c, Ui.mono(a, r.optString("room_name") + " · " + Fmt.range(Fmt.ms(r, "start_at"), Fmt.ms(r, "end_at")) + pt, 14, Ui.FG), 8);
        Ui.add(c, Ui.text(a, "목적: " + r.optString("purpose"), 14, Ui.FG), 6);
        String reason = Fmt.str(r, "reject_reason");
        if (!reason.isEmpty()) Ui.add(c, Ui.text(a, "관리자 멘트: " + reason, 13, Ui.BAD), 4);
        String status = r.optString("status");
        if ("approved".equals(status) && r.isNull("decided_by")) Ui.add(c, Ui.small(a, "자동 승인"), 4);
        else if (!r.isNull("granted_by")) Ui.add(c, Ui.small(a, "관리자 출입권한 부여"), 4);

        FlowLayout f = Ui.flow(a);
        int id = r.optInt("id");
        if ("pending".equals(status))
            f.addView(Ui.smallButton(a, "승인", Ui.GOOD, v -> act(() -> api.post("/api/admin/reservations/" + id + "/approve", null), "승인했습니다.")));
        if (!"rejected".equals(status)) {
            String label = "approved".equals(status) ? "승인 취소" : "반려";
            f.addView(Ui.smallButton(a, label, Ui.SECONDARY, v -> Ui.prompt(a, "신청을 반려할까요?", "학생에게 반려 사유가 표시됩니다.",
                    "관리자 멘트 (선택, 200자 이내)", "", true, "반려", true,
                    text -> act(() -> api.post("/api/admin/reservations/" + id + "/reject", reasonBody(text)), "반려했습니다."))));
        }
        if (f.getChildCount() > 0) Ui.add(c, f, 12);
        return c;
    }
}
