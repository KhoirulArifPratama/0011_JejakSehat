# -*- coding: utf-8 -*-
"""Susun Lampiran D (Diagram UML) dari PDF export draw.io, lalu gabungkan ke SRS."""
import pymupdf

SRC_PDF = r"C:\semester 5\PAM\JejakSehat\docs\diagrams\JejakSehat-Diagrams-v5.pdf"
SRS_PDF = r"C:\semester 5\PAM\JejakSehat_SRS_0011.pdf"
OUT_PDF = r"C:\semester 5\PAM\JejakSehat_SRS_0011_with_diagrams.pdf"
APPENDIX_PDF = r"C:\semester 5\PAM\JejakSehat\docs\diagrams\Lampiran-D-Diagram-UML.pdf"

A3W, A3H = 1191, 842          # A3 landscape (pt)
GREEN = (0.12, 0.44, 0.36)
GREY = (0.42, 0.45, 0.48)

TITLES = [
    "ERD (Entity Relationship Diagram)",
    "Use Case Diagram",
    "Activity Diagram - Registrasi & Login",
    "Activity Diagram - Perpanjangan Sesi & Logout",
    "Activity Diagram - Kelola Kunjungan",
    "Activity Diagram - Kelola Dokumen Medis",
    "Activity Diagram - Kelola Faskes (Admin)",
    "Activity Diagram - Kelola Anggota Keluarga",
    "Activity Diagram - Kelola Riwayat Kesehatan",
    "Kamus Data",
]


def content_bbox(page):
    """Bounding box isi halaman, mengabaikan latar penuh halaman."""
    area = page.rect.width * page.rect.height
    box = None
    for item in page.get_drawings():
        r = item["rect"]
        if r.width < 2 and r.height < 2:
            continue
        if r.width * r.height > 0.8 * area:
            continue
        box = r if box is None else box | r
    for blk in page.get_text("blocks"):
        r = pymupdf.Rect(blk[:4])
        if r.width * r.height > 0.8 * area:
            continue
        box = r if box is None else box | r
    return box


def add_frame(page, caption, page_no, total):
    page.draw_rect(pymupdf.Rect(28, 28, A3W - 28, A3H - 28),
                   color=(0.80, 0.84, 0.82), width=0.7)
    page.insert_text((44, 56), "LAMPIRAN D  -  DIAGRAM UML JEJAKSEHAT",
                     fontname="hebo", fontsize=10.5, color=GREEN)
    page.insert_text((44, 74), caption, fontname="helv", fontsize=9.5, color=GREY)
    page.insert_text((44, A3H - 40),
                     "Sumber: SRS JejakSehat v1.1", fontname="helv",
                     fontsize=8, color=GREY)
    txt = "Gambar D.%d  -  halaman %d dari %d" % (page_no, page_no, total)
    w = pymupdf.get_text_length(txt, fontname="helv", fontsize=8)
    page.insert_text((A3W - 44 - w, A3H - 40), txt, fontname="helv",
                     fontsize=8, color=GREY)


def place(page, src, pno, clip, caption, idx, total):
    add_frame(page, caption, idx, total)
    area = pymupdf.Rect(44, 86, A3W - 44, A3H - 56)
    page.show_pdf_page(area, src, pno, clip=clip)


def main():
    src = pymupdf.open(SRC_PDF)
    app = pymupdf.open()
    total = len(TITLES) + 1          # Kamus Data jadi 2 halaman

    # 1) sembilan diagram pertama: satu halaman per diagram
    for i in range(9):
        pno = i
        box = content_bbox(src[pno])
        box = pymupdf.Rect(box.x0 - 6, box.y0 - 6, box.x1 + 6, box.y1 + 6)
        page = app.new_page(width=A3W, height=A3H)
        place(page, src, pno, box, TITLES[i], i + 1, total)

    # 2) Kamus Data: potong jadi dua halaman pada batas antar-tabel
    kp = src[len(src) - 1]
    box = content_bbox(kp)
    # cari celah kosong terbesar di sekitar tengah (batas antar kartu tabel)
    rows = sorted([it["rect"] for it in kp.get_drawings()
                   if it["rect"].height > 1], key=lambda r: r.y0)
    target = box.y0 + box.height * 0.55
    gap_y = None
    best = None
    for a, b in zip(rows, rows[1:]):
        gap = b.y0 - a.y1
        mid = (a.y1 + b.y0) / 2
        if gap > 4 and box.y0 + 50 < mid < box.y1 - 50:
            score = gap - abs(mid - target) * 0.15
            if best is None or score > best:
                best, gap_y = score, mid
    if gap_y is None:
        gap_y = box.y0 + box.height / 2

    clip1 = pymupdf.Rect(box.x0 - 6, box.y0 - 6, box.x1 + 6, gap_y)
    clip2 = pymupdf.Rect(box.x0 - 6, gap_y, box.x1 + 6, box.y1 + 6)

    page = app.new_page(width=A3W, height=A3H)
    place(page, src, len(src) - 1, clip1, TITLES[9] + " (1/2)", 10, total)
    page = app.new_page(width=A3W, height=A3H)
    place(page, src, len(src) - 1, clip2, TITLES[9] + " (2/2)", 11, total)

    app.save(APPENDIX_PDF, deflate=True, garbage=3)

    # 3) gabungkan ke SRS: halaman pembatas + lampiran
    doc = pymupdf.open(SRS_PDF)
    divider = doc.new_page(pno=len(doc), width=595, height=842)

    divider.insert_text((64, 150), "LAMPIRAN D", fontname="hebo", fontsize=30,
                        color=GREEN)
    divider.insert_text((64, 182), "DIAGRAM UML", fontname="hebo", fontsize=30,
                        color=GREEN)
    divider.draw_line(pymupdf.Point(64, 200), pymupdf.Point(531, 200),
                      color=GREEN, width=2)
    divider.insert_text((64, 232),
                        "Kumpulan diagram perancangan sistem JejakSehat yang disusun",
                        fontname="helv", fontsize=11, color=(0.2, 0.2, 0.2))
    divider.insert_text((64, 250),
                        "berdasarkan SRS JejakSehat versi 1.1.",
                        fontname="helv", fontsize=11, color=(0.2, 0.2, 0.2))

    y = 292
    for i, t in enumerate(TITLES):
        num = "D.%d" % (i + 1)
        divider.insert_text((64, y), num, fontname="hebo", fontsize=10, color=GREEN)
        divider.insert_text((100, y), t, fontname="helv", fontsize=10,
                            color=(0.2, 0.2, 0.2))
        y += 22
        if i == 8:
            y += 0
    divider.insert_text((64, y + 10),
                        "Catatan: diagram disajikan pada halaman berukuran A3 landscape",
                        fontname="heit", fontsize=9, color=GREY)
    divider.insert_text((64, y + 24),
                        "agar teks tetap terbaca.",
                        fontname="heit", fontsize=9, color=GREY)

    doc.insert_pdf(app, start_at=len(doc))
    doc.set_toc(doc.get_toc() + [[1, "Lampiran D: Diagram UML", len(doc) - total]])
    doc.save(OUT_PDF, deflate=True, garbage=3)
    print("appendix:", APPENDIX_PDF)
    print("merged  :", OUT_PDF, "pages:", len(doc))


if __name__ == "__main__":
    main()
