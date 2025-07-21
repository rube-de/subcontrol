---
inclusion: always
---

# MCP Tool Usage Guidelines

## Available MCP Tools

### GitHub Integration (`mcp_github_*`)
- **Repository Management**: Create, fork, search repositories
- **Issue Management**: Create, update, comment on issues
- **Pull Request Workflow**: Create, review, merge PRs with comprehensive file change tracking
- **Code Analysis**: Get file contents, commits, branches, tags
- **Search Capabilities**: Search code, issues, repositories, users

**Best Practices:**
- Always specify exact repository owner/name format
- Use descriptive commit messages and PR titles
- Include relevant context in issue descriptions
- Leverage search before creating duplicates

### Web Browsing (`mcp_MCP_DOCKER_browser_*`)
- **Navigation**: Navigate to URLs, go back/forward, manage tabs
- **Interaction**: Click, type, hover, drag-and-drop, file uploads
- **Data Extraction**: Take screenshots, capture accessibility snapshots
- **Testing**: Generate Playwright tests, handle dialogs
- **Analysis**: Monitor network requests, console messages

**Best Practices:**
- Use accessibility snapshots over screenshots for better element interaction
- Always specify element descriptions for user permission
- Handle dialogs promptly to avoid blocking interactions
- Resize browser appropriately for responsive testing

### Documentation Access (`mcp_MCP_DOCKER_get_library_docs`)
- **Library Documentation**: Fetch up-to-date docs for popular libraries
- **Context-Aware**: Focus on specific topics within documentation
- **Token Management**: Control documentation size with token limits

**Usage Pattern:**
1. Use `resolve_library_id` to get exact library identifier
2. Call `get_library_docs` with resolved ID and optional topic focus
3. Specify token limits based on context needs

### Code Analysis (`mcp_repomix_docker_*`)
- **Repository Packaging**: Convert codebases to consolidated XML for analysis
- **Remote Repository Access**: Clone and analyze GitHub repositories
- **Content Search**: Grep-like functionality across packaged codebases
- **File System Access**: Read files and directories with security validation

**Best Practices:**
- Use compression for large repositories to reduce token usage
- Leverage include/exclude patterns to focus analysis
- Use grep functionality for targeted code searches
- Prefer incremental content retrieval over full codebase dumps

### Video Content (`mcp_MCP_DOCKER_get_transcript`)
- **YouTube Integration**: Extract transcripts from YouTube videos
- **Language Support**: Specify preferred transcript language
- **Content Analysis**: Process video content for documentation or learning

### Web Content (`mcp_fetch_fetch`)
- **URL Fetching**: Retrieve web content with markdown conversion
- **Content Control**: Manage response length and format
- **Progressive Loading**: Support for partial content retrieval

### Advanced Reasoning (`mcp_MCP_DOCKER_sequentialthinking`)
- **Complex Problem Solving**: Break down multi-step problems
- **Iterative Analysis**: Revise and refine thinking process
- **Hypothesis Testing**: Generate and verify solution approaches
- **Branching Logic**: Explore alternative solution paths

**When to Use:**
- Complex architectural decisions
- Multi-step implementation planning
- Problem diagnosis with multiple potential causes
- Design pattern selection and validation

## Tool Selection Guidelines

### For Code Development:
1. **GitHub tools** for repository operations and collaboration
2. **Repomix tools** for codebase analysis and understanding
3. **Documentation tools** for library reference and best practices

### For Testing and QA:
1. **Browser tools** for end-to-end testing and UI validation
2. **Sequential thinking** for test case design and coverage analysis
3. **GitHub tools** for test result reporting and issue tracking

### For Research and Learning:
1. **Fetch tools** for web content and documentation
2. **YouTube transcript** for video-based learning content
3. **Documentation tools** for official library references

### For Complex Problem Solving:
1. **Sequential thinking** for breaking down complex issues
2. **Repomix tools** for codebase context and analysis
3. **Documentation tools** for implementation guidance

## Error Handling Patterns

- **GitHub API Limits**: Implement retry logic and respect rate limits
- **Browser Timeouts**: Use wait conditions and handle dynamic content
- **Documentation Access**: Fall back to web fetch if library docs unavailable
- **File System Security**: Respect security validations in repomix tools

## Integration Workflows

### Code Review Process:
1. Use repomix to analyze codebase structure
2. Use GitHub tools to create PR and request reviews
3. Use browser tools to test changes in development environment
4. Use sequential thinking for complex review feedback

### Feature Development:
1. Use documentation tools to research implementation approaches
2. Use sequential thinking to plan implementation steps
3. Use GitHub tools to track progress and collaborate
4. Use browser tools to validate user experience

### Bug Investigation:
1. Use repomix to search for related code patterns
2. Use sequential thinking to analyze potential root causes
3. Use GitHub tools to check issue history and related changes
4. Use browser tools to reproduce issues in testing environment