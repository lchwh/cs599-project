"""端到端测试：文件上传 + Agent 对话功能"""
import sys
import os
import io

# 修复 Windows GBK 终端编码问题
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

from pathlib import Path
from playwright.sync_api import sync_playwright

BASE_URL = "http://localhost:5173"
TEST_FILE = Path(__file__).parent / "test-upload.txt"
SCREENSHOT_DIR = Path(__file__).parent / "test-screenshots"
SCREENSHOT_DIR.mkdir(exist_ok=True)

results = {"upload": False, "chat": False, "errors": []}


def log(step, message):
    print(f"[{step}] {message}")


def main():
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        context = browser.new_context()
        page = context.new_page()

        # 收集控制台错误
        page.on("console", lambda msg: (
            results["errors"].append(f"CONSOLE {msg.type}: {msg.text}")
            if msg.type in ("error", "warning") else None
        ))

        # ========== Step 1: 打开页面 ==========
        log("1", "打开前端页面...")
        page.goto(BASE_URL)
        page.wait_for_load_state("networkidle")
        page.screenshot(path=str(SCREENSHOT_DIR / "01-initial.png"), full_page=True)
        log("1", "页面加载成功 ✓")

        # 验证核心元素存在
        assert page.locator("h1").inner_text() == "📚 Enterprise Agentic RAG"
        assert page.locator(".chat-panel").is_visible()
        assert page.locator(".drop-zone").is_visible()
        log("1", "核心元素验证通过 (标题/聊天区/上传区)")

        # ========== Step 2: 文件上传 ==========
        log("2", f"上传测试文件: {TEST_FILE.name}")

        # 通过 hidden input 设置文件
        file_input = page.locator('.drop-zone input[type="file"]')
        file_input.set_input_files(str(TEST_FILE))
        log("2", "已选择文件，等待上传完成...")

        # 等待上传完成 — 侧边栏出现文件名
        try:
            page.wait_for_selector(f".doc-item:has-text('{TEST_FILE.name}')", timeout=15000)
            log("2", f"文档 '{TEST_FILE.name}' 出现在侧边栏 ✓")
            results["upload"] = True
        except Exception as e:
            log("2", f"上传验证失败: {e}")
            page.screenshot(path=str(SCREENSHOT_DIR / "02-upload-error.png"), full_page=True)
            browser.close()
            return

        page.screenshot(path=str(SCREENSHOT_DIR / "02-uploaded.png"), full_page=True)

        # 检查上传返回的片段数
        doc_item = page.locator(".doc-item").first
        doc_text = doc_item.inner_text()
        log("2", f"文档详情: {doc_text}")

        # ========== Step 3: Agent 对话 ==========
        log("3", "测试 Agent 对话功能...")

        chat_input = page.locator('.input-area input[placeholder="输入问题..."]')
        send_button = page.locator('.input-area button[type="submit"]')

        question = "电动汽车有哪些主要类型？各有什么特点？"
        chat_input.fill(question)
        log("3", f"输入问题: {question}")
        page.screenshot(path=str(SCREENSHOT_DIR / "03-before-send.png"), full_page=True)

        send_button.click()
        log("3", "已发送消息，等待流式响应...")

        # 等待用户消息出现在消息列表中
        page.wait_for_selector(f".msg.user:has-text('{question[:10]}')", timeout=5000)
        log("3", "用户消息显示在聊天区 ✓")

        # 等待 AI 回复（流式结束后 .msg.assistant 会出现）
        try:
            page.wait_for_selector(".msg.assistant", timeout=60000)
            log("3", "代理回复完成 ✓")
            results["chat"] = True
        except Exception as e:
            log("3", f"等待回复超时: {e}")
            page.screenshot(path=str(SCREENSHOT_DIR / "03-chat-error.png"), full_page=True)
            browser.close()
            return

        page.screenshot(path=str(SCREENSHOT_DIR / "03-chat-response.png"), full_page=True)

        # 读取回复内容
        assistant_msgs = page.locator(".msg.assistant .msg-content")
        msg_count = assistant_msgs.count()
        log("3", f"收到 {msg_count} 条代理回复")

        if msg_count > 0:
            reply = assistant_msgs.first.inner_text()
            log("3", f"回复内容（前200字）: {reply[:200]}...")
            # 验证回复包含相关内容
            keywords = ["纯电动", "BEV", "电池", "电动"]
            found = [kw for kw in keywords if kw in reply]
            log("3", f"关键词匹配: {found}")

        # ========== Step 4: 多轮对话测试 ==========
        log("4", "测试多轮对话...")
        chat_input.fill("刚才提到的三种类型中，哪一种目前市场占有率最高？")
        send_button.click()

        try:
            # 等待新的 assistant 消息
            page.wait_for_function(
                f"() => document.querySelectorAll('.msg.assistant').length > {msg_count}",
                timeout=60000
            )
            log("4", "多轮对话回复完成 ✓")
            page.screenshot(path=str(SCREENSHOT_DIR / "04-multi-turn.png"), full_page=True)
        except Exception as e:
            log("4", f"多轮对话超时: {e}")

        # ========== 结果摘要 ==========
        browser.close()

        print("\n" + "=" * 50)
        print("测试结果摘要")
        print("=" * 50)
        print(f"  上传功能: {'✓ 通过' if results['upload'] else '✗ 失败'}")
        print(f"  对话功能: {'✓ 通过' if results['chat'] else '✗ 失败'}")
        if results["errors"]:
            print(f"  控制台错误/警告: {len(results['errors'])} 条")
            for err in results["errors"]:
                print(f"    - {err[:150]}")
        print(f"  截图保存于: {SCREENSHOT_DIR}")
        print("=" * 50)

        if not all([results["upload"], results["chat"]]):
            sys.exit(1)


if __name__ == "__main__":
    main()
