# -*- coding: utf-8 -*-
"""
Script chuyển đổi file Markdown sang file Word (.docx)
Chạy: python convert_to_docx.py
Yêu cầu: pip install python-docx
"""
import os
import sys
import re

try:
    from docx import Document
    from docx.shared import Pt, Cm, Inches, RGBColor
    from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING, WD_BREAK
    from docx.enum.table import WD_ALIGN_VERTICAL
    from docx.oxml.ns import qn
    from docx.oxml import OxmlElement
except ImportError:
    print("ERROR: Chưa cài đặt python-docx")
    print("Vui lòng chạy: pip install python-docx")
    sys.exit(1)


def set_cell_border(cell, **kwargs):
    """Set cell borders."""
    tc = cell._tc
    tcPr = tc.get_or_add_tcPr()
    tcBorders = OxmlElement('w:tcBorders')
    for edge in ('top', 'left', 'bottom', 'right'):
        if edge in kwargs:
            border = OxmlElement(f'w:{edge}')
            border.set(qn('w:val'), 'single')
            border.set(qn('w:sz'), str(kwargs[edge].get('sz', 4)))
            border.set(qn('w:color'), kwargs[edge].get('color', '000000'))
            tcBorders.append(border)
    tcPr.append(tcBorders)


def add_page_break(doc):
    p = doc.add_paragraph()
    run = p.add_run()
    run.add_break(WD_BREAK.PAGE)


def setup_page(doc):
    """Thiết lập trang A4, lề theo quy định."""
    for section in doc.sections:
        section.page_height = Cm(29.7)
        section.page_width = Cm(21.0)
        section.top_margin = Cm(3)
        section.bottom_margin = Cm(2.5)
        section.left_margin = Cm(3)
        section.right_margin = Cm(2)


def setup_default_style(doc):
    """Thiết lập style mặc định Times New Roman 13pt."""
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Times New Roman'
    font.size = Pt(13)

    # Set Asian font
    rpr = style.element.get_or_add_rPr()
    rfonts = rpr.find(qn('w:rFonts'))
    if rfonts is None:
        rfonts = OxmlElement('w:rFonts')
        rpr.append(rfonts)
    rfonts.set(qn('w:eastAsia'), 'Times New Roman')
    rfonts.set(qn('w:ascii'), 'Times New Roman')
    rfonts.set(qn('w:hAnsi'), 'Times New Roman')

    # Paragraph format
    pf = style.paragraph_format
    pf.line_spacing_rule = WD_LINE_SPACING.MULTIPLE
    pf.line_spacing = 1.3
    pf.space_before = Pt(6)
    pf.space_after = Pt(6)


def add_page_number_footer(doc):
    """Thêm số trang vào footer."""
    for section in doc.sections:
        footer = section.footer
        p = footer.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER

        run = p.add_run()
        fldChar1 = OxmlElement('w:fldChar')
        fldChar1.set(qn('w:fldCharType'), 'begin')
        run._r.append(fldChar1)

        instrText = OxmlElement('w:instrText')
        instrText.text = 'PAGE'
        run._r.append(instrText)

        fldChar2 = OxmlElement('w:fldChar')
        fldChar2.set(qn('w:fldCharType'), 'end')
        run._r.append(fldChar2)


def add_chapter_title(doc, title):
    """Thêm tiêu đề chương."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(24)
    p.paragraph_format.space_after = Pt(24)
    run = p.add_run(title)
    run.bold = True
    run.font.size = Pt(16)
    run.font.name = 'Times New Roman'
    rpr = run._element.get_or_add_rPr()
    rfonts = OxmlElement('w:rFonts')
    rfonts.set(qn('w:eastAsia'), 'Times New Roman')
    rpr.append(rfonts)


def add_heading_1(doc, text):
    """Thêm heading 1."""
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(18)
    p.paragraph_format.space_after = Pt(12)
    run = p.add_run(text)
    run.bold = True
    run.font.size = Pt(14)
    run.font.name = 'Times New Roman'


def add_heading_2(doc, text):
    """Thêm heading 2."""
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    run.bold = True
    run.font.size = Pt(13)
    run.font.name = 'Times New Roman'


def add_heading_3(doc, text):
    """Thêm heading 3."""
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    run.bold = True
    run.italic = True
    run.font.size = Pt(13)
    run.font.name = 'Times New Roman'


def add_paragraph_text(doc, text, justify=True):
    """Thêm đoạn văn bản thường."""
    p = doc.add_paragraph()
    if justify:
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.first_line_indent = Cm(0.75)
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(13)
    rpr = run._element.get_or_add_rPr()
    rfonts = OxmlElement('w:rFonts')
    rfonts.set(qn('w:eastAsia'), 'Times New Roman')
    rpr.append(rfonts)


def add_table_caption(doc, text):
    """Thêm caption cho bảng (in đậm, canh trái, phía trên bảng)."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    run.bold = True
    run.font.size = Pt(13)
    run.font.name = 'Times New Roman'


def add_figure_caption(doc, text):
    """Thêm caption cho hình (in nghiêng, canh giữa, phía dưới hình)."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(12)
    run = p.add_run(text)
    run.italic = True
    run.bold = False
    run.font.size = Pt(13)
    run.font.name = 'Times New Roman'


def add_data_table(doc, headers, rows, col_widths=None):
    """Thêm bảng dữ liệu với header in đậm."""
    if not headers or not rows:
        return None

    table = doc.add_table(rows=1 + len(rows), cols=len(headers))
    table.style = 'Table Grid'
    table.alignment = WD_ALIGN_PARAGRAPH.CENTER

    # Header row
    hdr_cells = table.rows[0].cells
    for i, header in enumerate(headers):
        hdr_cells[i].text = ''
        p = hdr_cells[i].paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = p.add_run(header)
        run.bold = True
        run.font.size = Pt(12)
        run.font.name = 'Times New Roman'
        # Bold for header cells - bold entire cell
        for para in hdr_cells[i].paragraphs:
            for r in para.runs:
                r.bold = True
        # Set cell background to light gray
        tcPr = hdr_cells[i]._tc.get_or_add_tcPr()
        shd = OxmlElement('w:shd')
        shd.set(qn('w:fill'), 'D9D9D9')
        tcPr.append(shd)

    # Data rows
    for row_idx, row_data in enumerate(rows, start=1):
        row_cells = table.rows[row_idx].cells
        for i, cell_data in enumerate(row_data):
            if i < len(row_cells):
                row_cells[i].text = ''
                p = row_cells[i].paragraphs[0]
                p.alignment = WD_ALIGN_PARAGRAPH.LEFT
                run = p.add_run(str(cell_data))
                run.font.size = Pt(12)
                run.font.name = 'Times New Roman'
                rpr = run._element.get_or_add_rPr()
                rfonts = OxmlElement('w:rFonts')
                rfonts.set(qn('w:eastAsia'), 'Times New Roman')
                rpr.append(rfonts)

    # Set column widths if provided
    if col_widths:
        for i, width in enumerate(col_widths):
            for row in table.rows:
                if i < len(row.cells):
                    row.cells[i].width = width

    return table


def add_code_block(doc, code_text):
    """Thêm code block."""
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Cm(0.5)
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(code_text)
    run.font.name = 'Courier New'
    run.font.size = Pt(11)
    rpr = run._element.get_or_add_rPr()
    rfonts = OxmlElement('w:rFonts')
    rfonts.set(qn('w:eastAsia'), 'Courier New')
    rfonts.set(qn('w:ascii'), 'Courier New')
    rfonts.set(qn('w:hAnsi'), 'Courier New')
    rpr.append(rfonts)


def parse_markdown_table(lines, start_idx):
    """Parse markdown table, return (headers, rows, next_idx)."""
    headers = []
    rows = []
    i = start_idx

    # Parse header
    if i < len(lines) and '|' in lines[i]:
        headers = [c.strip() for c in lines[i].split('|') if c.strip()]
        i += 1
        # Skip separator
        if i < len(lines) and re.match(r'^\|[\s\-:|]+\|$', lines[i].strip()):
            i += 1
        # Parse rows
        while i < len(lines) and lines[i].strip().startswith('|') and '|' in lines[i][1:]:
            cells = [c.strip() for c in lines[i].split('|')]
            # Remove empty first/last from split
            if cells and cells[0] == '':
                cells = cells[1:]
            if cells and cells[-1] == '':
                cells = cells[:-1]
            if cells:
                rows.append(cells)
            i += 1
        # Filter headers - remove empty
        headers = [h for h in headers if h]

    return headers, rows, i


def md_to_docx(md_path, docx_path):
    """Chuyển đổi Markdown sang DOCX."""
    with open(md_path, 'r', encoding='utf-8') as f:
        lines = f.readlines()

    doc = Document()
    setup_page(doc)
    setup_default_style(doc)
    add_page_number_footer(doc)

    i = 0
    in_code_block = False
    code_buffer = []

    while i < len(lines):
        line = lines[i].rstrip('\n')
        stripped = line.strip()

        # Code block
        if stripped.startswith('```'):
            if in_code_block:
                # End code block
                if code_buffer:
                    add_code_block(doc, '\n'.join(code_buffer))
                code_buffer = []
                in_code_block = False
            else:
                in_code_block = True
            i += 1
            continue

        if in_code_block:
            code_buffer.append(line)
            i += 1
            continue

        # Skip horizontal rules
        if stripped == '---':
            add_page_break(doc)
            i += 1
            continue

        # Page break marker
        if stripped == '<div style="page-break-after: always"></div>':
            add_page_break(doc)
            i += 1
            continue

        # Headers
        if stripped.startswith('# '):
            text = stripped[2:].strip()
            add_chapter_title(doc, text)
            i += 1
            continue

        if stripped.startswith('## '):
            text = stripped[3:].strip()
            # Special chapter titles
            if text.startswith('CHƯƠNG') or text.startswith('MỞ ĐẦU') or text.startswith('KẾT LUẬN') or text.startswith('TÀI LIỆU') or text.startswith('PHỤ LỤC') or text.startswith('LỜI') or text.startswith('TÓM TẮT'):
                add_chapter_title(doc, text)
            else:
                add_heading_1(doc, text)
            i += 1
            continue

        if stripped.startswith('### '):
            text = stripped[4:].strip()
            add_heading_1(doc, text)
            i += 1
            continue

        if stripped.startswith('#### '):
            text = stripped[5:].strip()
            add_heading_2(doc, text)
            i += 1
            continue

        # Table
        if stripped.startswith('|') and '|' in stripped[1:]:
            # Check if next line is separator
            if i + 1 < len(lines) and re.match(r'^\|[\s\-:|]+\|$', lines[i+1].strip()):
                headers, rows, next_i = parse_markdown_table(lines, i)
                if headers and rows:
                    add_data_table(doc, headers, rows)
                    i = next_i
                    continue

        # Bold text marker (skip)
        # Lists
        if stripped.startswith('- ') or stripped.startswith('* '):
            text = stripped[2:].strip()
            # Remove bold/italic markers
            text = re.sub(r'\*\*(.+?)\*\*', r'\1', text)
            text = re.sub(r'\*(.+?)\*', r'\1', text)
            p = doc.add_paragraph(style='List Bullet')
            run = p.add_run(text)
            run.font.name = 'Times New Roman'
            run.font.size = Pt(13)
            rpr = run._element.get_or_add_rPr()
            rfonts = OxmlElement('w:rFonts')
            rfonts.set(qn('w:eastAsia'), 'Times New Roman')
            rpr.append(rfonts)
            i += 1
            continue

        if re.match(r'^\d+\.\s', stripped):
            text = re.sub(r'^\d+\.\s', '', stripped)
            text = re.sub(r'\*\*(.+?)\*\*', r'\1', text)
            p = doc.add_paragraph(style='List Number')
            run = p.add_run(text)
            run.font.name = 'Times New Roman'
            run.font.size = Pt(13)
            rpr = run._element.get_or_add_rPr()
            rfonts = OxmlElement('w:rFonts')
            rfonts.set(qn('w:eastAsia'), 'Times New Roman')
            rpr.append(rfonts)
            i += 1
            continue

        # Italic + bold
        if stripped.startswith('***'):
            text = stripped[3:].rstrip('*').strip()
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            run = p.add_run(text)
            run.bold = True
            run.italic = True
            run.font.size = Pt(13)
            run.font.name = 'Times New Roman'
            i += 1
            continue

        # Empty line
        if not stripped:
            i += 1
            continue

        # Regular paragraph - process bold/italic
        # Combine consecutive non-empty lines
        para_lines = []
        while i < len(lines):
            l = lines[i].rstrip('\n')
            sl = l.strip()
            if not sl:
                break
            if sl.startswith('#') or sl.startswith('|') or sl.startswith('```') or sl.startswith('---'):
                break
            if sl.startswith('- ') or sl.startswith('* '):
                break
            if re.match(r'^\d+\.\s', sl):
                break
            para_lines.append(sl)
            i += 1

        if para_lines:
            full_text = ' '.join(para_lines)
            # Process bold and italic
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
            p.paragraph_format.first_line_indent = Cm(0.75)

            # Process text with bold/italic
            current_pos = 0
            segments = []
            pattern = re.compile(r'(\*\*\*.+?\*\*\*|\*\*.+?\*\*|\*.+?\*)')

            last_end = 0
            for match in pattern.finditer(full_text):
                # Plain text before match
                if match.start() > last_end:
                    segments.append(('plain', full_text[last_end:match.start()]))

                matched = match.group(0)
                if matched.startswith('***'):
                    segments.append(('bold_italic', matched[3:-3]))
                elif matched.startswith('**'):
                    segments.append(('bold', matched[2:-2]))
                else:
                    segments.append(('italic', matched[1:-1]))
                last_end = match.end()

            if last_end < len(full_text):
                segments.append(('plain', full_text[last_end:]))

            if not segments:
                segments = [('plain', full_text)]

            for seg_type, seg_text in segments:
                if not seg_text:
                    continue
                run = p.add_run(seg_text)
                run.font.name = 'Times New Roman'
                run.font.size = Pt(13)
                rpr = run._element.get_or_add_rPr()
                rfonts = OxmlElement('w:rFonts')
                rfonts.set(qn('w:eastAsia'), 'Times New Roman')
                rpr.append(rfonts)
                if seg_type == 'bold':
                    run.bold = True
                elif seg_type == 'italic':
                    run.italic = True
                elif seg_type == 'bold_italic':
                    run.bold = True
                    run.italic = True

    doc.save(docx_path)
    print(f"Đã tạo file: {docx_path}")


if __name__ == '__main__':
    base_dir = os.path.dirname(os.path.abspath(__file__))
    md_path = os.path.join(base_dir, 'TieuLuan_ThietKeAppAndroid_BanHangDienTu.md')
    docx_path = os.path.join(base_dir, 'TieuLuan_ThietKeAppAndroid_BanHangDienTu.docx')

    if not os.path.exists(md_path):
        print(f"ERROR: Không tìm thấy file {md_path}")
        sys.exit(1)

    md_to_docx(md_path, docx_path)
    print("Hoàn thành!")
