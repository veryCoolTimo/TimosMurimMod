#!/usr/bin/env python3
"""
Генератор текстур для Timo's Murim Mod
Использует OpenRouter API для генерации pixel art текстур
"""

import os
import sys
import argparse
import base64
import requests
from pathlib import Path
from dotenv import load_dotenv

# Загружаем .env из корня проекта
PROJECT_ROOT = Path(__file__).parent.parent
load_dotenv(PROJECT_ROOT / ".env")

OPENROUTER_API_KEY = os.getenv("OPENROUTER_API_KEY")
OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"

# Модели для генерации изображений через OpenRouter
IMAGE_MODELS = [
    "nanobanana/nanobanana",  # Основная модель
    "openai/dall-e-3",        # Fallback
]


def generate_texture(prompt: str, output_path: str, size: int = 16) -> bool:
    """
    Генерирует текстуру через OpenRouter API

    Args:
        prompt: Описание текстуры
        output_path: Путь для сохранения
        size: Размер текстуры (16, 32, 64)

    Returns:
        True если успешно, False иначе
    """
    if not OPENROUTER_API_KEY:
        print("ERROR: OPENROUTER_API_KEY не установлен в .env")
        return False

    # Улучшаем промпт для pixel art
    enhanced_prompt = f"""Generate a {size}x{size} pixel art texture for Minecraft mod.
Style: pixel art, game asset, clean edges, no anti-aliasing
Theme: martial arts / cultivation / murim
Subject: {prompt}
Requirements: transparent background if needed, game-ready"""

    headers = {
        "Authorization": f"Bearer {OPENROUTER_API_KEY}",
        "Content-Type": "application/json",
        "HTTP-Referer": "https://github.com/veryCoolTimo/TimosMurimMod",
        "X-Title": "Timo's Murim Mod"
    }

    # Пробуем разные модели
    for model in IMAGE_MODELS:
        print(f"Trying model: {model}")

        payload = {
            "model": model,
            "messages": [
                {
                    "role": "user",
                    "content": enhanced_prompt
                }
            ],
            "max_tokens": 1000
        }

        try:
            response = requests.post(OPENROUTER_URL, headers=headers, json=payload, timeout=60)
            response.raise_for_status()

            result = response.json()

            # Проверяем наличие изображения в ответе
            if "choices" in result and len(result["choices"]) > 0:
                content = result["choices"][0].get("message", {}).get("content", "")

                # Если есть base64 изображение
                if "data:image" in content or content.startswith("iVBOR"):
                    save_image(content, output_path)
                    print(f"SUCCESS: Текстура сохранена в {output_path}")
                    return True
                else:
                    print(f"Model {model} returned text, not image. Trying next...")
                    continue

        except requests.exceptions.RequestException as e:
            print(f"Error with {model}: {e}")
            continue

    print("ERROR: Не удалось сгенерировать текстуру ни одной моделью")
    return False


def save_image(content: str, output_path: str):
    """Сохраняет изображение из base64 или URL"""
    output = Path(output_path)
    output.parent.mkdir(parents=True, exist_ok=True)

    # Если это base64
    if content.startswith("data:image"):
        # Извлекаем base64 часть
        base64_data = content.split(",")[1]
        image_data = base64.b64decode(base64_data)
    elif content.startswith("iVBOR"):
        image_data = base64.b64decode(content)
    else:
        # Возможно это URL
        response = requests.get(content)
        image_data = response.content

    with open(output, "wb") as f:
        f.write(image_data)


def create_placeholder(output_path: str, size: int = 16, color: str = "magenta"):
    """
    Создаёт placeholder текстуру (для тестирования без API)
    """
    try:
        from PIL import Image, ImageDraw
    except ImportError:
        print("PIL not installed. Run: pip install Pillow")
        return False

    colors = {
        "magenta": (255, 0, 255),
        "cyan": (0, 255, 255),
        "red": (255, 0, 0),
        "blue": (0, 0, 255),
        "green": (0, 255, 0),
    }

    img = Image.new("RGBA", (size, size), colors.get(color, (255, 0, 255)))

    # Добавляем крест для visibility
    draw = ImageDraw.Draw(img)
    draw.line([(0, 0), (size-1, size-1)], fill=(0, 0, 0), width=1)
    draw.line([(size-1, 0), (0, size-1)], fill=(0, 0, 0), width=1)

    output = Path(output_path)
    output.parent.mkdir(parents=True, exist_ok=True)
    img.save(output)
    print(f"PLACEHOLDER: Создан {output_path}")
    return True


def main():
    parser = argparse.ArgumentParser(description="Генератор текстур для Murim Mod")
    parser.add_argument("prompt", help="Описание текстуры")
    parser.add_argument("--output", "-o", required=True, help="Путь для сохранения")
    parser.add_argument("--size", "-s", type=int, default=16, choices=[16, 32, 64], help="Размер текстуры")
    parser.add_argument("--placeholder", "-p", action="store_true", help="Создать placeholder вместо генерации")
    parser.add_argument("--color", "-c", default="magenta", help="Цвет placeholder'а")

    args = parser.parse_args()

    if args.placeholder:
        success = create_placeholder(args.output, args.size, args.color)
    else:
        success = generate_texture(args.prompt, args.output, args.size)

    sys.exit(0 if success else 1)


if __name__ == "__main__":
    main()
