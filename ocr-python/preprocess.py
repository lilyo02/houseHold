import cv2
import sys
import os
import pytesseract

# 파일명 인자로 받기
filename = sys.argv[1]

base_dir = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', 'uploads'))
input_path = os.path.join(base_dir, filename)
output_path = os.path.join(base_dir, 'processed_' + filename)

print("입력 경로:", input_path)
print("저장 경로:", output_path)
print("파일 존재 여부:", os.path.exists(input_path))


# 이미지 로드
image = cv2.imread(input_path)
if image is None:
    print("이미지 로드 실패:", input_path)
    sys.exit()

# 전처리
gray = cv2.cvtColor(image, cv2.COLOR_BGR2GRAY)
blurred = cv2.medianBlur(gray, 3)
thresh = cv2.threshold(blurred, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU)[1]

scale = 2  # 2배 확대
thresh = cv2.resize(thresh, None, fx=scale, fy=scale, interpolation=cv2.INTER_CUBIC)

# 저장
success = cv2.imwrite(output_path, thresh)
print("전처리 이미지 저장 성공 여부:", success)

custom_config = r'--oem 3 --psm 6 -c tessedit_char_whitelist=0123456789원,./-'
text = pytesseract.image_to_string(thresh, config=custom_config)

print("[OCR 결과]")
print(text)