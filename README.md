# Mermaid Macro

Draw [Mermaid](https://mermaid.js.org/) diagrams in XWiki pages.

* Committers: see [xwiki-committers](https://github.com/xwiki/xwiki-committers/blob/master/xwiki-contrib.yaml)
* [Documentation & Download](https://extensions.xwiki.org/xwiki/bin/view/Extension/Mermaid%20Macro/)
* [Issue Tracker](https://jira.xwiki.org/browse/MERMAID)
* Communication: [Forum](https://forum.xwiki.org/), [Chat](https://dev.xwiki.org/xwiki/bin/view/Community/Chat)
* [Development Practices](https://dev.xwiki.org)
* Minimal XWiki version supported: XWiki 15.10
* License: LGPL 2.1+
* Translations: N/A
* Sonar Dashboard: [![Status](https://sonarcloud.io/api/project_badges/measure?project=org.xwiki.contrib.mermaid:macro-mermaid&metric=alert_status)](https://sonarcloud.io/dashboard?id=org.xwiki.contrib.mermaid:macro-mermaid)
* Continuous Integration Status: [![Build Status](https://ci.xwiki.org/job/XWiki%20Contrib/job/mermaid/job/master/badge/icon)](https://ci.xwiki.org/job/XWiki%20Contrib/job/mermaid/job/master/)

This extension is the continuation of the Mermaid Macro first published by Michael Xin as `xinnj:mermaid-macro` (up to version 1.1): installing or upgrading to version 2.0.0 or later replaces it. Thanks to Michael Xin for creating it.

## Notes

* Diagrams are drawn with mermaid.js's `strict` security level, and can't add their own CSS rules (`themeCSS`): use the theme variables (`themeVariables`) to change their colors and fonts.
* Diagram labels can't contain form fields.
* The `eventmodeling` diagram type isn't supported.
* The standalone WYSIWYG editor displays the source of the diagrams, not the diagrams (editing in place displays them).
* Links that should open in a new tab (`click ... _blank`) open in the same tab: mermaid.js's `strict` security level removes their target.
* The macro is available in all the wikis of the farm, which needs programming right when installing it (as in 1.1). Users of a wiki where it isn't installed need view right on the `Macros.macroMermaid` page of the wiki where it is.
