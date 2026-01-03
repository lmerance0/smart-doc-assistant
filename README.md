# 🤖 Enterprise Smart Doc Assistant (企业级智能文档问答助手)

> 基于 Spring AI Alibaba + RAG (检索增强生成) + 通义千问大模型的企业级知识库解决方案。

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green)
![Spring AI](https://img.shields.io/badge/Spring%20AI%20Alibaba-1.0.0--M2-blue)

## 📖 项目简介

本项目旨在解决传统企业知识库检索效率低、大模型存在“幻觉”且无法获取企业私有数据的问题。
通过 RAG 架构，将企业私有文档（如 PDF、Wiki、规章制度）解析并向量化存储。当用户提问时，系统通过向量检索匹配相关知识片段，注入 Prompt 上下文，从而让大模型生成精准、基于事实的回答。

## 🚀 核心特性

- **Spring AI Alibaba 生态落地**：无缝集成阿里云 DashScope (通义千问 Qwen-Turbo) 模型。
- **RAG 架构实践**：实现了完整的 ETL 流程（文档读取 -> 文本分块 -> 向量化 -> 向量存储 -> 检索）。
- **自定义向量存储引擎**：针对 Spring AI Milestone 版本依赖问题，手动实现了基于内存的 `VectorStore`，深入理解向量检索底层原理。
- **Prompt Engineering**：精心设计的系统提示词，有效防止模型回答越界，确保回复的专业性。
- **流式对话**：支持标准 RESTful 接口与流式交互（可选）。

## 🛠️ 技术栈

- **后端框架**: Spring Boot 3.3.4
- **AI 框架**: Spring AI Alibaba 1.0.0-M2
- **大模型**: Alibaba TongYi Qianwen (Qwen-Turbo)
- **Embedding**: text-embedding-v1
- **构建工具**: Maven
- **版本控制**: Git

## 🏃‍♂️ 快速开始 (Quick Start)

### 1. 克隆项目
```bash
git clone https://github.com/你的用户名/smart-doc-assistant.git