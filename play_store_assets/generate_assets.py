from PIL import Image, ImageDraw, ImageFont
import os

os.makedirs("D:/Walk2Earn/Walk2Earn/play_store_assets", exist_ok=True)

# 1. App Icon (512x512)
icon = Image.new("RGB", (512, 512), color=(16, 16, 16))
draw = ImageDraw.Draw(icon)

# Draw glowing background circle/footprint aesthetic
draw.ellipse([80, 80, 432, 432], fill=(30, 30, 30), outline=(0, 255, 178), width=6)
draw.ellipse([140, 140, 372, 372], fill=(20, 20, 20))

# Draw text "W2E"
try:
    font_large = ImageFont.truetype("arial.ttf", 110)
    font_small = ImageFont.truetype("arial.ttf", 36)
except:
    font_large = ImageFont.load_default()
    font_small = ImageFont.load_default()

draw.text((256, 210), "W2E", fill=(255, 255, 255), font=font_large, anchor="mm")
draw.text((256, 300), "WALK2EARN", fill=(212, 175, 55), font=font_small, anchor="mm")

icon.save("D:/Walk2Earn/Walk2Earn/play_store_assets/app_icon_512x512.png")
print("Generated app_icon_512x512.png")

# 2. Feature Graphic (1024x500)
feat = Image.new("RGB", (1024, 500), color=(16, 16, 16))
draw_feat = ImageDraw.Draw(feat)

# Draw decorative card background
draw_feat.rounded_rectangle([40, 40, 984, 460], radius=24, fill=(30, 30, 30), outline=(212, 175, 55), width=3)

try:
    font_title = ImageFont.truetype("arial.ttf", 64)
    font_sub = ImageFont.truetype("arial.ttf", 28)
except:
    font_title = ImageFont.load_default()
    font_sub = ImageFont.load_default()

draw_feat.text((512, 200), "WALK2EARN", fill=(255, 255, 255), font=font_title, anchor="mm")
draw_feat.text((512, 280), "MOVE MORE. EARN MORE.", fill=(0, 255, 178), font=font_sub, anchor="mm")
draw_feat.text((512, 330), "Track Steps • Daily Rewards • Gift Cards", fill=(160, 160, 160), font=font_sub, anchor="mm")

feat.save("D:/Walk2Earn/Walk2Earn/play_store_assets/feature_graphic_1024x500.png")
print("Generated feature_graphic_1024x500.png")
