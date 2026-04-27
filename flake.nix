{
  description = "Java Gradle Development Environment";

  inputs = {
    nixpkgs = {
      url = "github:nixos/nixpkgs/b12141ef619e0a9c1c84dc8c684040326f27cdcc";
    };
  };

  outputs =
    { self, nixpkgs }:
    let
      system = "x86_64-linux";
      pkgs = import nixpkgs { inherit system; };
      jdkWithFX = (pkgs.jdk21.override { enableJavaFX = true; });
    in
    {
      devShells.${system}.default = pkgs.mkShell {
        buildInputs = with pkgs; [
          jdkWithFX
          gradle
        ];

        shellHook = ''
          export JAVA_HOME="${jdkWithFX}/lib/openjdk"
          echo "☕ Java (Gradle) Dev Environment Loaded"
          echo "Run 'gradle init' to scaffold the project."
        '';
      };
    };
}
