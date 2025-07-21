# Branch Protection Rules Configuration

This document outlines the recommended branch protection rules for the Subscription Manager repository to ensure code quality and security.

## Main Branch Protection

### Required Status Checks
Configure the following status checks as required for the `main` branch:

#### Core Checks (Required)
- `Run Tests` - Unit test execution
- `Build APK` - Application build verification
- `Code Coverage` - Coverage analysis (80% minimum)
- `Android Lint` - Android-specific code analysis
- `Quality Gate` - Overall build quality validation
- `PR Validation` - Pull request validation and analysis
- `Security Check` - Security vulnerability scanning

#### Static Analysis (Required)
- `Detekt Analysis` - Kotlin static code analysis
- `Security Scanning` - SARIF security vulnerability analysis

#### Release Checks (Required for release branches)
- `Pre-Release Tests` - Comprehensive testing before release
- `Build Release APK` - Release build verification
- `Security Scan Release` - Security analysis of release artifacts

#### Optional Checks (Recommended)
- `UI Tests` - Multi-device UI testing (may be flaky on some configurations)
- `Dependency Vulnerability Check` - Third-party security analysis
- `All Checks Status` - Aggregated status of all workflows

### Protection Rules

#### Require Pull Request Reviews
- **Required reviewers**: 1
- **Dismiss stale reviews**: ✅ Enabled
- **Require review from code owners**: ✅ Enabled
- **Restrict pushes that create files**: ✅ Enabled

#### Require Status Checks
- **Require branches to be up to date**: ✅ Enabled
- **Required status checks**: See list above

#### Restrict Pushes
- **Restrict pushes to matching branches**: ✅ Enabled
- **Allow force pushes**: ❌ Disabled
- **Allow deletions**: ❌ Disabled

#### Additional Settings
- **Require linear history**: ✅ Enabled (optional)
- **Include administrators**: ✅ Enabled
- **Allow auto-merge**: ✅ Enabled (optional)

## Develop Branch Protection

### Required Status Checks
Configure the following status checks as required for the `develop` branch:

#### Core Checks (Required)
- `Run Tests` - Unit test execution
- `Build APK` - Application build verification
- `Detekt Analysis` - Static code analysis

#### Optional Checks
- `Code Coverage` - Coverage analysis (warning only)
- `Security Scanning` - Vulnerability analysis (warning only)

### Protection Rules

#### Require Pull Request Reviews
- **Required reviewers**: 1
- **Dismiss stale reviews**: ✅ Enabled
- **Require review from code owners**: ❌ Disabled (optional)

#### Require Status Checks
- **Require branches to be up to date**: ✅ Enabled
- **Required status checks**: See core checks above

#### Restrict Pushes
- **Restrict pushes to matching branches**: ✅ Enabled
- **Allow force pushes**: ❌ Disabled
- **Allow deletions**: ❌ Disabled

## Configuration Steps

### 1. Navigate to Repository Settings
1. Go to your repository on GitHub
2. Click on "Settings" tab
3. Select "Branches" from the left sidebar

### 2. Add Branch Protection Rule for Main
1. Click "Add rule"
2. Enter branch name pattern: `main`
3. Configure settings as outlined above
4. Save the rule

### 3. Add Branch Protection Rule for Develop
1. Click "Add rule"
2. Enter branch name pattern: `develop`
3. Configure settings as outlined above
4. Save the rule

### 4. Create CODEOWNERS File
Create a `.github/CODEOWNERS` file to define code ownership:

```
# Global owners
* @team-leads @senior-developers

# Android specific
*.kt @android-team
*.xml @android-team
build.gradle* @build-team

# CI/CD
.github/ @devops-team @senior-developers

# Documentation
*.md @tech-writers @team-leads
```

## Workflow Integration

### Status Check Names
The following status check names should be configured in branch protection:

#### Main Branch (Required)
```
Run Tests
Build APK
Code Coverage
Android Lint
Quality Gate
PR Validation
Security Check
Detekt Analysis
Security Scanning
All Checks Status
```

#### Release Branches (Additional Required)
```
Pre-Release Tests
Build Release APK
Security Scan Release
Validate Release
```

#### Optional/Recommended
```
UI Tests
Dependency Vulnerability Check
Merge Requirements Check
```

### Bypass Options
Consider allowing bypass for:
- Emergency hotfixes (with proper approval)
- Automated dependency updates (with additional validation)
- Documentation-only changes (reduced requirements)

## Monitoring and Maintenance

### Regular Reviews
- Monthly review of protection rules effectiveness
- Quarterly assessment of required vs optional checks
- Annual review of code ownership assignments

### Metrics to Track
- PR merge time impact
- False positive rate from required checks
- Security issue detection rate
- Code quality trend analysis

### Troubleshooting Common Issues

#### Check Failures
1. **Flaky Tests**: Move to optional or improve test stability
2. **Slow Builds**: Optimize CI configuration or increase timeouts
3. **False Security Alerts**: Update suppressions or improve scanning rules

#### Process Issues
1. **Blocked PRs**: Ensure clear escalation path for urgent fixes
2. **Review Bottlenecks**: Consider increasing reviewer pool
3. **Merge Conflicts**: Encourage frequent rebasing and smaller PRs

## Emergency Procedures

### Hotfix Process
1. Create hotfix branch from main
2. Apply minimal necessary changes
3. Request emergency review bypass if needed
4. Merge with reduced requirements
5. Follow up with full validation

### Rollback Process
1. Identify problematic commit
2. Create revert PR
3. Fast-track through reduced checks
4. Deploy and monitor
5. Post-incident review

This configuration ensures high code quality while maintaining development velocity and providing flexibility for emergency situations.