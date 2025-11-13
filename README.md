# Deep Research Agent

A Java-based AI agent that autonomously conducts comprehensive research on any topic using OpenAI's GPT models, Google Custom Search, and intelligent web scraping.

## Overview

This Deep Research Agent implements the ReAct (Reasoning + Acting) pattern to perform multi-step autonomous research. Unlike simple search tools, it plans research strategies, evaluates source credibility, and synthesizes information across multiple iterations to produce comprehensive reports.

## Features

- **Autonomous Research Planning**: Uses LLM to create structured research plans with key questions
- **Multi-Step Iteration**: Conducts up to 10 research cycles, each building on previous findings
- **Intelligent Source Evaluation**: Ranks sources by credibility (prioritizes .edu, .gov, peer-reviewed journals)
- **Dynamic Query Generation**: Agent decides what to search next based on gathered information
- **Web Scraping**: Extracts clean text content from web pages using Jsoup
- **Cost Tracking**: Monitors OpenAI API token usage and estimated costs
- **Configurable Parameters**: All settings managed through configuration file
- **Comprehensive Report Generation**: Synthesizes findings into structured reports with citations

## Architecture

### Core Components

1. **ResearchAgent**: Main orchestrator implementing the ReAct loop
2. **OpenAiService**: Handles LLM API calls with cost tracking
3. **GoogleSearchService**: Integrates with Google Custom Search API
4. **WebScraper**: Extracts and cleans content from web pages
5. **SourceEvaluator**: Evaluates and ranks source credibility

### Research Flow

```
User Query
    |
    v
Planning Phase (LLM generates research plan)
    |
    v
Research Loop (10 iterations):
    - Think: What to search next?
    - Act: Execute search and evaluate sources
    - Observe: Scrape and analyze content
    - Reflect: Determine if more research needed
    |
    v
Synthesis Phase (Generate comprehensive report)
    |
    v
Final Report + Cost Summary
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- OpenAI API key
- Google Custom Search API key and Search Engine ID

## Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd DeepResearchAgent
```

### 2. Configure API Keys

Create or edit `src/main/resources/config.properties`:

```properties
# OpenAI Configuration
openai.api.key=YOUR_OPENAI_API_KEY
openai.model=gpt-3.5-turbo
openai.temperature=0.7

# Google Search Configuration
google.api.key=YOUR_GOOGLE_API_KEY
google.search.engine.id=YOUR_SEARCH_ENGINE_ID
google.max.results=10

# Research Agent Configuration
agent.max.iterations=10
agent.min.trust.score=5

# Web Scraper Configuration
scraper.timeout.ms=10000
scraper.max.content.length=5000
```

### 3. Get API Keys

**OpenAI API Key:**
- Visit https://platform.openai.com/api-keys
- Create a new API key
- Add to config.properties

**Google Custom Search:**
- Go to https://console.cloud.google.com/
- Enable Custom Search API
- Create API credentials
- Create a Search Engine at https://programmablesearchengine.google.com/
- Get your Search Engine ID (cx parameter)

### 4. Build the Project

```bash
mvn clean compile
```

## Usage

### Run the Agent

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

### Example Session

```
Deep Research Agent v1.0
============================================================

Enter your research topic: What are AI agents and how do they work?

Starting research on: What are AI agents and how do they work?
============================================================

Research Plan:
1. Define AI agents and their core characteristics
2. Explain the architecture and components of AI agents
3. Describe how AI agents make decisions and take actions
4. Identify real-world applications of AI agents
5. Discuss future trends in AI agent development

--- Iteration 1 ---
Thought: AI agent definition components
Cleaned search query: AI agent definition components
Found 3 results
  AI agents: Definition, examples, and types | Google Cloud - Score: 9/10
  What even is an AI agent? : r/AI_Agents - Score: 2/10
  Artificial intelligence - Wikipedia - Score: 7/10
Selected: AI agents: Definition, examples, and types | Google Cloud (Score: 9/10)
Action: SEARCH: AI agent definition components
SCRAPE: https://cloud.google.com/discover/what-are-ai-agents
Scraping: https://cloud.google.com/discover/what-are-ai-agents
Observation: AI agents are software systems that use AI to pursue goals...

[... additional iterations ...]

============================================================
FINAL REPORT
============================================================

[Comprehensive research report with executive summary, findings, and conclusions]

Cost Summary:
  Tokens used: 12,456
  Estimated cost: $0.0249

Sources Consulted:
1. https://cloud.google.com/discover/what-are-ai-agents
2. https://en.wikipedia.org/wiki/Intelligent_agent
3. https://www.nature.com/articles/ai-agents-2024
[... additional sources]
```

## Configuration Options

### Agent Settings

- `agent.max.iterations`: Maximum research cycles (default: 10)
- `agent.min.trust.score`: Minimum source quality score 0-10 (default: 5)

### OpenAI Settings

- `openai.model`: GPT model to use (gpt-3.5-turbo, gpt-4, etc.)
- `openai.temperature`: Creativity parameter 0.0-1.0 (default: 0.7)

### Scraper Settings

- `scraper.timeout.ms`: Request timeout in milliseconds (default: 10000)
- `scraper.max.content.length`: Maximum characters per page (default: 5000)

## Source Evaluation

The agent evaluates source credibility using multiple criteria:

### Trust Scores (0-10)

**Tier 1 (9-10): Premier Sources**
- Peer-reviewed journals (Nature, Science)
- Government agencies (NASA, NIH, CDC)
- International organizations (WHO, UN)

**Tier 2 (7-8): Highly Credible**
- Academic preprint servers (arXiv)
- Educational institutions (.edu domains)
- Quality news outlets (BBC, Reuters)

**Tier 3 (5-6): Reliable**
- Wikipedia
- Commercial sites with good reputation
- Unknown domains with HTTPS

**Tier 4 (2-4): Low Trust**
- Social media (Reddit, Twitter, Facebook)
- Forums and Q&A sites
- Personal blogs

**Tier 5 (0-1): Untrusted**
- Known spam domains
- Sites without HTTPS
- Blacklisted sources

### Evaluation Factors

- Top-level domain (.edu, .gov, .org, .com)
- Specific domain reputation
- HTTPS encryption
- Blacklist status

## Project Structure

```
DeepResearchAgent/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── agent/
│   │   │   │   └── ResearchAgent.java
│   │   │   ├── google/
│   │   │   │   ├── GoogleSearchService.java
│   │   │   │   ├── SearchResult.java
│   │   │   │   └── SearchService.java
│   │   │   ├── llm/
│   │   │   │   └── OpenAiService.java
│   │   │   ├── web/
│   │   │   │   ├── EvaluatedSource.java
│   │   │   │   ├── SourceEvaluator.java
│   │   │   │   └── WebScraper.java
│   │   │   ├── Main.java
│   │   │   └── TestEvaluator.java
│   │   └── resources/
│   │       └── config.properties
│   └── test/
├── pom.xml
└── README.md
```

## Dependencies

- **OkHttp**: HTTP client for API requests
- **Jackson**: JSON parsing
- **Jsoup**: HTML parsing and web scraping
- **Google API Client**: Custom Search integration

## Cost Estimation

### OpenAI API Pricing (as of 2025)

- GPT-3.5-turbo: ~$0.002 per 1K tokens
- GPT-4: ~$0.03 per 1K tokens (input), ~$0.06 per 1K tokens (output)

### Typical Research Session

- Tokens: 10,000 - 30,000
- Cost with GPT-3.5: $0.02 - $0.06
- Cost with GPT-4: $0.30 - $0.90

### Google Custom Search

- Free tier: 100 queries per day
- Paid: $5 per 1,000 queries


## Troubleshooting

### Common Issues

**"Could not load config.properties"**
- Ensure file exists in `src/main/resources/`
- Check that API keys are set correctly

**"OpenAI API error: 401"**
- Verify your OpenAI API key is valid
- Check for leading/trailing spaces in config

**"Google API error: 403"**
- Verify Google API key is enabled
- Check Custom Search API is activated in Google Cloud Console
- Ensure Search Engine ID is correct

**"No results found"**
- Check internet connection
- Verify Google Search Engine is configured to search entire web
- Try different search queries

**High costs**
- Reduce `agent.max.iterations` for testing
- Use gpt-3.5-turbo instead of gpt-4
- Decrease `scraper.max.content.length` to reduce tokens

## Future Enhancements

- Parallel search and scraping for faster research
- Multi-agent collaboration (researcher, fact-checker, critic)
- Citation extraction with source attribution
- Export reports to PDF/HTML formats
- Database persistence for knowledge reuse
- Fact-checking across contradictory sources
- Advanced stopping criteria with confidence scoring

