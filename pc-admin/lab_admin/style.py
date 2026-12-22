"""앱 전체 스타일 (흰 바탕, 웹 관리자·출입 단말과 같은 파랑)."""
from PySide6.QtCore import Qt
from PySide6.QtGui import QColor, QPalette


def apply_theme(app) -> None:
    """Windows 다크 모드여도 웹 관리자와 같은 밝은 화면으로 그린다."""
    app.setStyle("Fusion")
    try:
        app.styleHints().setColorScheme(Qt.ColorScheme.Light)
    except AttributeError:
        pass
    pal = QPalette()
    for role, color in {
        QPalette.Window: "#ffffff", QPalette.WindowText: "#1d2731", QPalette.Base: "#ffffff",
        QPalette.AlternateBase: "#f8f9fa", QPalette.Text: "#1d2731", QPalette.Button: "#ffffff",
        QPalette.ButtonText: "#1d2731", QPalette.Highlight: "#d6dce2", QPalette.HighlightedText: "#1d2731",
        QPalette.ToolTipBase: "#1d2731", QPalette.ToolTipText: "#ffffff", QPalette.PlaceholderText: "#8a95a0",
        QPalette.Link: "#005a9c",
    }.items():
        pal.setColor(role, QColor(color))
    pal.setColor(QPalette.Disabled, QPalette.Text, QColor("#8a95a0"))
    pal.setColor(QPalette.Disabled, QPalette.ButtonText, QColor("#8a95a0"))
    pal.setColor(QPalette.Disabled, QPalette.WindowText, QColor("#8a95a0"))
    app.setPalette(pal)
    app.setStyleSheet(QSS)


QSS = """
* { font-family: 'Malgun Gothic', 'Segoe UI'; font-size: 13px; color: #1d2731; }
QMainWindow, QDialog, QWidget#central { background: #ffffff; }
QWidget#sidebar { background: #f3f5f7; border-right: 1px solid #d6dce2; }
QLabel[h1="true"] { font-size: 20px; font-weight: 700; }
QLabel[h2="true"] { font-size: 15px; font-weight: 700; margin-top: 8px; }
QLabel[muted="true"] { color: #56626e; }
QLabel#brand { font-size: 15px; font-weight: 700; padding: 4px 4px 0 4px; }
QLabel#who { color: #56626e; padding: 0 4px 6px 4px; }
QLabel[banner="alert"] { background: #fbeeed; color: #b73734; border: 1px solid #e8c4c2; border-radius: 4px; padding: 10px 12px; font-weight: 600; }
QLabel[banner="info"] { background: #eaeef1; color: #1d2731; border: 1px solid #d6dce2; border-radius: 4px; padding: 10px 12px; }

QListWidget#nav { background: transparent; border: none; outline: none; }
QListWidget#nav::item { padding: 9px 10px; border-radius: 4px; margin: 1px 0; }
QListWidget#nav::item:hover { background: #eaeef1; }
QListWidget#nav::item:selected { background: #e8f2fa; color: #005a9c; font-weight: 600; }

QPushButton { background: #ffffff; border: 1px solid #a9b3bd; border-radius: 4px; padding: 6px 12px; }
QPushButton:hover { background: #eaeef1; }
QPushButton:pressed { background: #d6dce2; }
QPushButton:disabled { color: #8a95a0; background: #f3f5f7; border-color: #d6dce2; }
QPushButton[kind="primary"] { background: #0070c0; color: #ffffff; border-color: #0070c0; font-weight: 600; }
QPushButton[kind="primary"]:hover { background: #005a9c; }
QPushButton[kind="primary"]:disabled { background: #8a95a0; border-color: #8a95a0; }
QPushButton[kind="danger"], QPushButton[danger="true"] { background: #b73734; color: #ffffff; border-color: #b73734; font-weight: 600; }
QPushButton[seg] { border-radius: 0; padding: 6px 14px; margin-left: -1px; }
QPushButton[seg="first"] { border-top-left-radius: 4px; border-bottom-left-radius: 4px; margin-left: 0; }
QPushButton[seg="last"] { border-top-right-radius: 4px; border-bottom-right-radius: 4px; }
QPushButton[seg]:checked { background: #e8f2fa; color: #005a9c; font-weight: 600; }
QPushButton[stat="true"] { text-align: left; padding: 8px 16px; border: 1px solid #d6dce2; border-radius: 4px; font-size: 14px; color: #1d2731; }
QPushButton[stat="true"][attn="true"] { color: #955c13; font-weight: 700; }
QPushButton[printer="ok"] { background: #ffffff; border: 1px solid #08764d; color: #08764d; font-weight: 700; }
QPushButton[printer="down"] { background: #fbeeed; border: 1px solid #b73734; color: #b73734; font-weight: 700; }
QPushButton[printer="mg"] { background: #eaeef1; border: 1px solid #a9b3bd; color: #56626e; }
QPushButton#notifyBtn { padding: 6px 10px; }

QLineEdit, QPlainTextEdit, QComboBox, QSpinBox, QDateEdit, QTimeEdit {
  background: #ffffff; border: 1px solid #a9b3bd; border-radius: 4px; padding: 5px 8px; }
QLineEdit:focus, QPlainTextEdit:focus, QComboBox:focus, QSpinBox:focus, QDateEdit:focus, QTimeEdit:focus { border-color: #0070c0; }
QLineEdit:read-only { background: #f3f5f7; }
QGroupBox { border: 1px solid #d6dce2; border-radius: 4px; margin-top: 14px; padding: 16px 12px 12px 12px; font-weight: 700; }
QGroupBox::title { subcontrol-origin: margin; left: 12px; padding: 0 4px; }
QTableWidget { border: 1px solid #d6dce2; border-radius: 4px; gridline-color: #eaeef1; alternate-background-color: #f8f9fa; selection-background-color: #d6dce2; selection-color: #1d2731; }
QHeaderView::section { background: #f3f5f7; border: none; border-bottom: 1px solid #d6dce2; padding: 6px 8px; font-weight: 600; color: #1d2731; }
QStatusBar { background: #f3f5f7; border-top: 1px solid #d6dce2; }
QProgressBar { border: 1px solid #a9b3bd; border-radius: 4px; text-align: center; height: 18px; }
QProgressBar::chunk { background: #955c13; border-radius: 5px; }
QScrollArea, QScrollArea > QWidget > QWidget { background: #ffffff; }
QTableWidget { background: #ffffff; }
QToolTip { background: #1d2731; color: #ffffff; border: none; padding: 4px 6px; }
"""
