#!/usr/bin/env python3
"""
Поиск документации для Fabric/Minecraft разработки
Использует Perplexity API через OpenRouter
"""

import os
import sys
import argparse
import requests
from pathlib import Path
from dotenv import load_dotenv

PROJECT_ROOT = Path(__file__).parent.parent
load_dotenv(PROJECT_ROOT / ".env")

OPENROUTER_API_KEY = os.getenv("OPENROUTER_API_KEY")
PERPLEXITY_API_KEY = os.getenv("PERPLEXITY_API_KEY")
OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions"
PERPLEXITY_URL = "https://api.perplexity.ai/chat/completions"


def search_docs(query: str, source: str = "auto") -> str:
    """
    Ищет документацию по запросу

    Args:
        query: Поисковый запрос
        source: "perplexity", "openrouter", или "auto"

    Returns:
        Найденная информация
    """
    enhanced_query = f"""Search for Minecraft Fabric mod development documentation.
Query: {query}
Focus on: Fabric API 1.21.1, modern Minecraft modding practices, code examples
Provide: code examples if available, links to official docs"""

    # Пробуем Perplexity напрямую если есть ключ
    if PERPLEXITY_API_KEY and source in ["perplexity", "auto"]:
        result = search_perplexity(enhanced_query)
        if result:
            return result

    # Fallback на OpenRouter
    if OPENROUTER_API_KEY and source in ["openrouter", "auto"]:
        result = search_openrouter(enhanced_query)
        if result:
            return result

    return "ERROR: No API keys configured. Add PERPLEXITY_API_KEY or OPENROUTER_API_KEY to .env"


def search_perplexity(query: str) -> str:
    """Поиск через Perplexity API напрямую"""
    headers = {
        "Authorization": f"Bearer {PERPLEXITY_API_KEY}",
        "Content-Type": "application/json"
    }

    payload = {
        "model": "llama-3.1-sonar-small-128k-online",
        "messages": [
            {"role": "user", "content": query}
        ]
    }

    try:
        response = requests.post(PERPLEXITY_URL, headers=headers, json=payload, timeout=30)
        response.raise_for_status()
        result = response.json()
        return result["choices"][0]["message"]["content"]
    except Exception as e:
        print(f"Perplexity error: {e}", file=sys.stderr)
        return None


def search_openrouter(query: str) -> str:
    """Поиск через OpenRouter с online моделью"""
    headers = {
        "Authorization": f"Bearer {OPENROUTER_API_KEY}",
        "Content-Type": "application/json",
        "HTTP-Referer": "https://github.com/veryCoolTimo/TimosMurimMod",
        "X-Title": "Timo's Murim Mod"
    }

    payload = {
        "model": "perplexity/llama-3.1-sonar-small-128k-online",
        "messages": [
            {"role": "user", "content": query}
        ]
    }

    try:
        response = requests.post(OPENROUTER_URL, headers=headers, json=payload, timeout=30)
        response.raise_for_status()
        result = response.json()
        return result["choices"][0]["message"]["content"]
    except Exception as e:
        print(f"OpenRouter error: {e}", file=sys.stderr)
        return None


def main():
    parser = argparse.ArgumentParser(description="Поиск документации Fabric/Minecraft")
    parser.add_argument("query", help="Поисковый запрос")
    parser.add_argument("--source", "-s", default="auto",
                       choices=["auto", "perplexity", "openrouter"],
                       help="Источник поиска")

    args = parser.parse_args()

    result = search_docs(args.query, args.source)
    print(result)


if __name__ == "__main__":
    main()
