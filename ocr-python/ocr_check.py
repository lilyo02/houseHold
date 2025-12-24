import cv2
import pytesseract
import re
import json
import requests

# Tesseract 실행 파일 경로
pytesseract.pytesseract.tesseract_cmd = r'C:\Program Files\Tesseract-OCR\tesseract.exe'

# 이미지 불러오기
img = cv2.imread(r'C:\Users\erin0\Documents\workspace-spring-tool-suite-4-4.28.1.RELEASE\FinalProject\uploads\가계부 예시.jpg')
gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
text = pytesseract.image_to_string(gray, lang='kor')

# OCR 결과 출력
print("📄 OCR 결과:")
print(text)

# ----------- 여기서부터 파싱 시작 ----------
lines = text.split('\n')
lines = [line.strip() for line in lines if line.strip()]

dates, places, outcomes, balances = [], [], [], []

for line in lines:
    line_no_space = line.replace(' ', '')  # 띄어쓰기 제거한 버전

    if re.match(r'\d{4}\.\d{2}\.\d{2}', line):
        dates.append(line)
    elif '출금' in line_no_space or '줄금' in line_no_space:
        amount = re.findall(r'\d[\d,]*원', line_no_space)
        if amount:
            outcomes.append(amount[0])
    elif '잔액' in line_no_space:
        amount = re.findall(r'\d[\d,]*원', line_no_space)
        if amount:
            balances.append(amount[0])
    elif any(x in line for x in ['케 이 알', '블 루', '카 카 오']):
        places.append(line.replace('(', '').strip())


# 개수 확인 후 정리
count = min(len(dates), len(places), len(outcomes), len(balances))
print(f"\n🔎 날짜:{len(dates)}, 사용처:{len(places)}, 출금:{len(outcomes)}, 잔액:{len(balances)} → 사용: {count}개")

entries = []
for i in range(count):
    entry = {
        '날짜': dates[i],
        '사용처': places[i],
        '출금액': outcomes[i],
        '잔액': balances[i]
    }
    entries.append(entry)

# 결과 출력
print("\n✅ 정렬된 가계부 항목:")
for e in entries:
    print(e)


with open(r'C:\Users\erin0\Documents\workspace-spring-tool-suite-4-4.28.1.RELEASE\FinalProject\uploads\ocr_result.json', "w", encoding="utf-8") as f:
    json.dump(entries, f, ensure_ascii=False, indent=2)

res = requests.post("http://localhost:8080/ocr-save", json=entries)
print(res.status_code, res.text)