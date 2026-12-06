from django.contrib.auth.password_validation import validate_password
from rest_framework import serializers

from .models import CustomUser


class UsuarioSerializer(serializers.ModelSerializer):
    class Meta:
        model = CustomUser
        fields = ["id", "username", "email", "first_name", "last_name", "telefono", "rol"]
        read_only_fields = ["id", "rol"]


class RegistroSerializer(serializers.ModelSerializer):
    email = serializers.EmailField()
    password = serializers.CharField(write_only=True, validators=[validate_password])

    class Meta:
        model = CustomUser
        fields = ["id", "username", "email", "first_name", "last_name", "telefono", "password"]
        read_only_fields = ["id"]

    def validate_email(self, valor):
        valor = valor.strip().lower()
        if CustomUser.objects.filter(email__iexact=valor).exists():
            raise serializers.ValidationError("Ya existe un usuario con este correo.")
        return valor

    def create(self, validated_data):
        return CustomUser.objects.create_user(**validated_data, rol=CustomUser.Rol.CIUDADANO)


class LoginSerializer(serializers.Serializer):
    username = serializers.CharField()
    password = serializers.CharField(write_only=True)


class CambiarPasswordSerializer(serializers.Serializer):
    password_actual = serializers.CharField(write_only=True)
    password_nueva = serializers.CharField(write_only=True, validators=[validate_password])

    def validate_password_actual(self, valor):
        if not self.context["request"].user.check_password(valor):
            raise serializers.ValidationError("La contraseña actual no es correcta.")
        return valor

    def validate(self, datos):
        if datos["password_actual"] == datos["password_nueva"]:
            raise serializers.ValidationError("La nueva contraseña debe ser diferente a la actual.")
        return datos
