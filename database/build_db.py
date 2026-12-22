import csv, json, os, sys

from pathlib import Path

PROJECT_ROOT = Path(__file__).resolve().parent.parent
DATABASE_DIR = PROJECT_ROOT / "database"
OUT_PATH = PROJECT_ROOT / "shared/src/commonMain/composeResources/files/content.json"

def init_csv():
    with open(OUT_PATH, encoding="utf-8") as f:
        data = json.load(f)
    fixes = {
        "tiger": ("Тигр", "Тигрица", "Тигр", "Дикий, напористый и бесстрашный."),
        "snake": ("Змея", "Змея", "Змея", "Гибкая, искушающая и загадочная."),
        "lion": ("Лев", "Львица", "Лев", "Властный, гордый и требовательный."),
        "black_cat": ("Чёрная кошка", "Чёрная кошка", "Чёрная кошка", "Игривая, провокационная и загадочная.")
    }
    for t in data["totems"]:
        if t["totem_id"] in fixes:
            t["name_male_ru"], t["name_female_ru"], t["name_neutral_ru"], t["description_ru"] = fixes[t["totem_id"]]
    for sec in ["tasks", "penalties", "totems", "toys", "categories"]:
        rows = data[sec]
        with open(DATABASE_DIR / f"{sec}.csv", "w", newline="", encoding="utf-8-sig") as f:
            w = csv.DictWriter(f, fieldnames=list(rows[0].keys()))
            w.writeheader()
            for r in rows:
                row = r.copy()
                if "toy_ids" in row:
                    row["toy_ids"] = ",".join(row["toy_ids"]) if row["toy_ids"] else ""
                for k, v in row.items():
                    if isinstance(v, bool): row[k] = int(v)
                    elif v is None: row[k] = ""
                w.writerow(row)
    print("CSV экспортированы в database/")

def read_csv(name):
    with open(DATABASE_DIR / f"{name}.csv", encoding="utf-8-sig") as f:
        return list(csv.DictReader(f))

to_int = lambda v: int(v) if v != "" else None
to_bool = lambda v: str(v).strip() in ("1", "true", "True")
to_str = lambda v: v if v != "" else None
to_list = lambda v: [x.strip() for x in v.split(",") if x.strip()] if v != "" else None

def build_json():
    cats = [{"category_id": r["category_id"], "name_en": r["name_en"], "content_type": r["content_type"], "description_en": r["description_en"], "name_ru": r["name_ru"], "description_ru": r["description_ru"], "enabled": to_bool(r["enabled"])} for r in read_csv("categories")]
    toys = [{"toy_id": r["toy_id"], "name_en": r["name_en"], "category_id": r["category_id"], "penetrative": to_bool(r["penetrative"]), "description_en": r["description_en"], "safety_note": to_str(r["safety_note"]), "name_ru": r["name_ru"], "description_ru": r["description_ru"], "safety_note_ru": to_str(r["safety_note_ru"]), "image_asset": r["image_asset"], "enabled": to_bool(r["enabled"])} for r in read_csv("toys")]
    totems = [{"totem_id": r["totem_id"], "name_male_en": r["name_male_en"], "name_female_en": r["name_female_en"], "name_neutral_en": r["name_neutral_en"], "description_en": r["description_en"], "name_male_ru": r["name_male_ru"], "name_female_ru": r["name_female_ru"], "name_neutral_ru": r["name_neutral_ru"], "description_ru": r["description_ru"], "image_asset": r["image_asset"], "sort_order": int(r["sort_order"]), "enabled": to_bool(r["enabled"])} for r in read_csv("totems")]
    tasks = [{"task_id": r["task_id"], "level": int(r["level"]), "mode": int(r["mode"]), "scenario_type": r["scenario_type"], "participant_count": int(r["participant_count"]), "active_role": r["active_role"], "partner_1_role": r["partner_1_role"], "partner_2_role": to_str(r["partner_2_role"]), "active_gender": r["active_gender"], "partner_1_gender": r["partner_1_gender"], "partner_2_gender": to_str(r["partner_2_gender"]), "category_id": r["category_id"], "toy_ids": to_list(r["toy_ids"]), "duration_seconds": to_int(r["duration_seconds"]), "orgasm_allowed": to_bool(r["orgasm_allowed"]), "text_en": r["text_en"], "text_ru": r["text_ru"], "safety_note": to_str(r["safety_note"]), "safety_note_ru": to_str(r["safety_note_ru"]), "enabled": to_bool(r["enabled"])} for r in read_csv("tasks")]
    pens = [{"penalty_id": r["penalty_id"], "intensity_level": int(r["intensity_level"]), "mode": int(r["mode"]), "recipient_count": int(r["recipient_count"]), "active_gender": r["active_gender"], "partner_1_gender": r["partner_1_gender"], "partner_2_gender": to_str(r["partner_2_gender"]), "category_id": r["category_id"], "toy_ids": to_list(r["toy_ids"]), "duration_seconds": to_int(r["duration_seconds"]), "text_en": r["text_en"], "text_ru": r["text_ru"], "safety_note": to_str(r["safety_note"]), "safety_note_ru": to_str(r["safety_note_ru"]), "enabled": to_bool(r["enabled"])} for r in read_csv("penalties")]

    valid_cats, valid_toys = {c["category_id"] for c in cats}, {t["toy_id"] for t in toys}
    errs = [f"{i.get('task_id') or i.get('penalty_id')}: bad ref" for i in tasks + pens if i["category_id"] not in valid_cats or any(t not in valid_toys for t in (i["toy_ids"] or []))]
    if errs: sys.exit("Ошибки:\n" + "\n".join(errs))

    with open(OUT_PATH, "w", encoding="utf-8") as f:
        json.dump({"tasks": tasks, "penalties": pens, "totems": totems, "toys": toys, "categories": cats}, f, ensure_ascii=False, indent=2)
    print(f"OK: {len(tasks)} tasks, {len(pens)} penalties, {len(totems)} totems -> {OUT_PATH}")

if __name__ == "__main__":
    if "--init" in sys.argv: init_csv()
    build_json()
