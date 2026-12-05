param([Parameter(Mandatory = $true)][string]$SourceRoot)
$ErrorActionPreference = "Stop"
$path = Join-Path (Resolve-Path -LiteralPath $SourceRoot).Path "fr/superbroche/mcreator/custombook/element/types/CustomBook.java"
$source = [IO.File]::ReadAllText($path).Replace("`r`n", "`n")
# 2026.3 merged the former IItem capability into IMCItemProvider.
$source = $source.Replace('import net.mcreator.element.types.interfaces.IItem;', 'import net.mcreator.element.types.interfaces.IMCItemProvider;')
$source = $source.Replace('implements IItem,', 'implements IMCItemProvider,')
[IO.File]::WriteAllText($path, $source, [Text.UTF8Encoding]::new($false))
