# Push this project to GitHub

These steps take the project from the zip to your own GitHub repository,
with the tags `etape1` to `etape5` that the brief asks for.

You need Git installed (`git --version` to check) and a GitHub account.

## 1. Unzip and open a terminal in the folder

```bash
cd path/to/station-meteo
```

## 2. Tell Git who you are (only once per computer)

```bash
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
```

Use the same email as your GitHub account.

## 3. Create the local repository and the first commit

```bash
git init -b main
git add .
git commit -m "feat: connected weather station with sensors, mqtt ingestion, history and live dashboard"
```

## 4. Add the step tags

The brief asks for one tag per step. The code already contains every step,
so all five tags point to this commit.

```bash
git tag etape1
git tag etape2
git tag etape3
git tag etape4
git tag etape5
```

## 5. Create the repository on GitHub

1. Go to https://github.com/new
2. Repository name: `station-meteo`
3. Leave **Add a README**, **.gitignore** and **license** unticked (the project already has them)
4. Click **Create repository**

## 6. Push the code and the tags

Replace `YOUR_USERNAME` with your GitHub username:

```bash
git remote add origin https://github.com/YOUR_USERNAME/station-meteo.git
git push -u origin main
git push origin --tags
```

When Git asks for a password, GitHub needs a **personal access token**, not your
account password. Create one at https://github.com/settings/tokens
(classic token, scope `repo`), then paste it as the password.

### Shortcut with the GitHub CLI

If you have `gh` installed and are logged in (`gh auth login`), steps 5 and 6 become:

```bash
gh repo create station-meteo --public --source=. --push
git push origin --tags
```

## 7. Check

Open `https://github.com/YOUR_USERNAME/station-meteo`:
- the files and the README are shown on the main page
- the **Tags** list (under the branch selector) shows `etape1` to `etape5`

Send this link to the teacher.

## Later changes

```bash
git add .
git commit -m "fix: describe what changed"
git push
```
