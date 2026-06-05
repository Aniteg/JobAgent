import time
import json
import uuid
import requests
import os
import logging
from typing import Dict, Optional
import re
from appium import webdriver
from appium.options.android import UiAutomator2Options
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import TimeoutException, NoSuchElementException

# ==================== 配置 ====================
# 从环境变量读取或使用默认值
MAX_JOBS = int(os.getenv("MAX_JOBS", "10"))
TARGET_CITY = os.getenv("TARGET_CITY", "南京")
DEVICE_NAME = os.getenv("DEVICE_NAME", "your-device-name")
APP_PACKAGE = "com.hpbr.bosszhipin"
APP_ACTIVITY = ".module.launcher.WelcomeActivity"
APPIUM_SERVER = os.getenv("APPIUM_SERVER", "http://localhost:4723")
BASE_URL = os.getenv("BASE_URL", "http://localhost:8080")

# API 地址
AI_API_URL = f"{BASE_URL}/api/chat/ask"
JOB_URL = f"{BASE_URL}/job/do"
REPORT_URL = f"{BASE_URL}/job/report?rpid="

# ==================== 日志 ====================
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    datefmt='%Y-%m-%d %H:%M:%S'
)
logger = logging.getLogger(__name__)


# ==================== 工具函数 ====================
def wait_for_element(driver, by, value, timeout=10, raise_on_fail=False):
    try:
        return WebDriverWait(driver, timeout).until(EC.presence_of_element_located((by, value)))
    except TimeoutException:
        if raise_on_fail: raise
        return None


def wait_for_clickable(driver, by, value, timeout=10, raise_on_fail=False):
    try:
        return WebDriverWait(driver, timeout).until(EC.element_to_be_clickable((by, value)))
    except TimeoutException:
        if raise_on_fail: raise
        return None


def safe_click(element, desc=""):
    for _ in range(2):
        try:
            element.click()
            return True
        except:
            time.sleep(0.5)
    return False


def find_swipe_container(driver):
    ids = ["com.hpbr.bosszhipin:id/view_pager", "view_pager"]
    for cid in ids:
        try:
            return driver.find_element(By.ID, cid)
        except:
            pass
    try:
        return driver.find_element(By.CLASS_NAME, "androidx.viewpager.widget.ViewPager")
    except:
        pass
    try:
        return driver.find_element(By.CLASS_NAME, "androidx.recyclerview.widget.RecyclerView")
    except:
        pass
    return None


def swipe_left_safe(driver):
    container = find_swipe_container(driver)
    if container:
        bounds = container.get_attribute("bounds")
        match = re.search(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]', bounds)
        if match:
            x1, y1, x2, y2 = map(int, match.groups())
            width = x2 - x1
            start_x = x2 - int(width * 0.2)
            end_x = x1 + int(width * 0.2)
            center_y = (y1 + y2) // 2
            driver.swipe(start_x, center_y, end_x, center_y, duration=500)
            return
    size = driver.get_window_size()
    driver.swipe(size['width'] * 0.8, size['height'] * 0.5, size['width'] * 0.2, size['height'] * 0.5, duration=500)


def wait_for_detail_stable(driver):
    wait_for_element(driver, By.ID, "com.hpbr.bosszhipin:id/tv_job_salary", timeout=10)
    time.sleep(1)


# ==================== 数据获取 ====================
def get_company_name(driver):
    locators = [
        (By.XPATH, "//android.widget.TextView[@resource-id='com.hpbr.bosszhipin:id/tv_com_name']"),
        (By.XPATH, "//android.widget.TextView[contains(@text, '公司')]"),
    ]
    for by, value in locators:
        try:
            elem = WebDriverWait(driver, 5).until(EC.presence_of_element_located((by, value)))
            text = elem.text.strip()
            if text and len(text) < 50: return text
        except:
            continue
    try:
        all_tvs = driver.find_elements(By.CLASS_NAME, "android.widget.TextView")
        for tv in all_tvs:
            text = tv.text.strip()
            if text and 2 <= len(text) <= 30 and "薪资" not in text and "经验" not in text:
                return text
    except:
        pass
    return "未获取到"


def get_current_job_info(driver):
    info = {k: "未获取到" for k in ["岗位名称", "薪资", "地点", "经验", "学历", "岗位描述", "公司名称", "岗位HR"]}

    # 获取岗位字段
    for id_val in ["tv_job_name", "tv_position_name"]:
        try:
            info["岗位名称"] = driver.find_element(By.ID, f"com.hpbr.bosszhipin:id/{id_val}").text; break
        except:
            pass
    try:
        info["薪资"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_job_salary").text
    except:
        pass
    try:
        info["地点"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_required_location").text
    except:
        pass
    try:
        info["经验"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_required_work_exp").text
    except:
        pass
    try:
        info["学历"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_required_degree").text
    except:
        pass
    try:
        info["岗位描述"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_description").text
    except:
        pass
    try:
        info["公司名称"] = get_company_name(driver)
    except:
        pass
    try:
        info["岗位HR"] = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/tv_boss_name").text
    except:
        pass

    return info


# ==================== 业务逻辑 ====================
def init_driver():
    options = UiAutomator2Options()
    options.platform_name = 'Android'
    options.device_name = DEVICE_NAME
    options.app_package = APP_PACKAGE
    options.app_activity = APP_ACTIVITY
    options.no_reset = True
    options.unicode_keyboard = True
    options.reset_keyboard = True
    options.automation_name = 'UiAutomator2'
    return webdriver.Remote(APPIUM_SERVER, options=options)


def select_city(driver, city_name):
    # 点击角标
    try:
        safe_click(
            wait_for_clickable(driver, By.ID, "com.hpbr.bosszhipin:id/img_corner_mark", timeout=5, raise_on_fail=False))
    except:
        pass

    # 点击筛选
    filter_btn = wait_for_clickable(driver, By.ID, "com.hpbr.bosszhipin:id/tv_btn_action")
    safe_click(filter_btn)
    time.sleep(1)

    # 输入城市
    search_input = wait_for_element(driver, By.ID, "com.hpbr.bosszhipin:id/city_search_et")
    safe_click(search_input)
    time.sleep(0.5)

    input_success = False
    try:
        driver.execute_script("mobile: type", {"text": city_name})
        input_success = True
    except:
        try:
            os.system(f'adb -s {DEVICE_NAME} shell input text "{city_name}"')
            input_success = True
        except:
            try:
                driver.set_clipboard_text(city_name)
                driver.press_keycode(279)
                input_success = True
            except:
                pass

    if not input_success: raise Exception("输入失败")

    time.sleep(1.5)

    # 选择城市
    try:
        first_city = wait_for_clickable(driver, By.XPATH,
                                        "//androidx.recyclerview.widget.RecyclerView//android.widget.TextView[1]",
                                        timeout=5)
        safe_click(first_city)
    except:
        try:
            city_elem = wait_for_clickable(driver, By.XPATH, f"//android.widget.TextView[@text='{city_name}']")
            safe_click(city_elem)
        except:
            all_tvs = driver.find_elements(By.CLASS_NAME, "android.widget.TextView")
            for tv in all_tvs:
                if tv.text and tv.text not in ["筛选城市", "搜索城市名/拼音"] and len(tv.text) <= 10:
                    safe_click(tv)
                    break
    time.sleep(2)


def handle_chat_and_back(driver, message):
    # 检查活跃度
    try:
        active_elem = driver.find_element(By.ID, "com.hpbr.bosszhipin:id/boss_label_tv")
        active_text = active_elem.text.strip()
        if "月内活跃" in active_text or re.search(r"近\d+年活跃", active_text):
            return False
    except:
        pass

    # 点击沟通
    chat_btn = wait_for_clickable(driver, By.ID, "com.hpbr.bosszhipin:id/btn_chat", timeout=8)
    if not chat_btn: return False
    safe_click(chat_btn)
    time.sleep(2)

    # 关闭弹窗
    try:
        confirm = driver.find_element(By.ID, "android:id/button1")
        if confirm.is_displayed(): confirm.click()
        time.sleep(0.5)
    except:
        pass

    # 输入消息
    input_box = None
    for _ in range(3):
        try:
            input_box = WebDriverWait(driver, 3).until(
                EC.presence_of_element_located((By.ID, "com.hpbr.bosszhipin:id/editText_with_scrollbar")))
            break
        except:
            try:
                input_box = WebDriverWait(driver, 2).until(EC.presence_of_element_located(
                    (By.XPATH, "//android.widget.EditText[@hint='介绍自己回复率更高哦~']")))
                break
            except:
                pass

    if not input_box: return False

    input_box.click()
    time.sleep(0.3)
    input_box.clear()
    input_box.send_keys(message)
    time.sleep(0.5)

    # 发送
    send_xpath = "//android.widget.LinearLayout[@resource-id='com.hpbr.bosszhipin:id/chat_functions']/android.widget.LinearLayout/android.widget.ImageView"
    try:
        send_btn = WebDriverWait(driver, 5).until(EC.element_to_be_clickable((By.XPATH, send_xpath)))
        send_btn.click()
    except:
        try:
            driver.find_element(By.ID, "com.hpbr.bosszhipin:id/iv_send").click()
        except:
            try:
                imgs = driver.find_elements(By.XPATH,
                                            "//android.widget.ImageView[@clickable='true' and @enabled='true']")
                if imgs: imgs[-1].click()
            except:
                return False
    time.sleep(1.5)

    # 收尾
    try:
        driver.hide_keyboard()
    except:
        pass
    time.sleep(0.5)
    driver.back()
    wait_for_detail_stable(driver)
    return True


# ==================== 主流程 ====================
def main():
    driver = None
    try:
        driver = init_driver()
        logger.info("BOSS直聘自动化启动")

        # 等待首页
        wait_for_element(driver, By.ID, "com.hpbr.bosszhipin:id/tv_position_name", timeout=30)

        # 选择城市
        select_city(driver, TARGET_CITY)

        # 进入第一个岗位
        first_card = wait_for_element(driver, By.ID, "com.hpbr.bosszhipin:id/cl_card_container")
        safe_click(first_card)
        wait_for_detail_stable(driver)

        # 批量处理
        rpid = str(uuid.uuid4())
        logger.info(f"新批次 rpid: {rpid}")

        for i in range(MAX_JOBS):
            logger.info(f"处理第 {i + 1} 个岗位")
            info = get_current_job_info()

            # 构建AI请求数据
            job_data = f"【岗位名称】{info['岗位名称']} 【薪资待遇】{info['薪资']} 【工作地点】{info['地点']} 【岗位描述】{info['岗位描述']} JobDescriptPost"
            reply_message = "您好，请问这个岗位还招人吗？"
            ai_success = False

            try:
                response = requests.post(AI_API_URL, params={'question': job_data}, timeout=30)
                result = response.json()
                if str(result.get("status", "")).lower() == "true":
                    reply_message = result.get("msg", reply_message)
                    reply_message += f"【文本内容由应聘者自建Agent助手结合自身简历生成，期待您的回复，{rpid}】"
                    ai_success = True
            except Exception as e:
                logger.error(f"AI调用失败: {e}")

            if not ai_success:
                logger.info("AI生成失败，跳过")
                if i < MAX_JOBS - 1:
                    swipe_left_safe(driver)
                    wait_for_detail_stable()
                continue

            # 执行沟通
            chat_success = handle_chat_and_back(driver, reply_message)
            if chat_success:
                # 推送数据
                post_data = {
                    "jobTitle": info["岗位名称"],
                    "salaryRange": info["薪资"],
                    "workLocation": info["地点"],
                    "requiredExperience": info["经验"],
                    "educationRequirement": info["学历"],
                    "jobDescription": info["岗位描述"],
                    "companyName": info["公司名称"],
                    "recruiterContact": info["岗位HR"],
                    "rpid": rpid
                }
                try:
                    requests.post(JOB_URL, data=json.dumps(post_data), headers={'Content-Type': 'application/json'})
                except:
                    pass

            # 切换下一个
            if i < MAX_JOBS - 1:
                swipe_left_safe(driver)
                wait_for_detail_stable()

        # 结束报告
        try:
            requests.get(REPORT_URL + rpid, timeout=10)
        except:
            pass

    except Exception as e:
        logger.error(f"脚本错误: {e}", exc_info=True)
    finally:
        if driver:
            driver.quit()
            logger.info("脚本结束")


if __name__ == '__main__':
    main()