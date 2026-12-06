from django.contrib.auth import authenticate
from rest_framework import status
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView
from rest_framework_simplejwt.tokens import RefreshToken

from .models import CustomUser
from .serializers import (
    CambiarPasswordSerializer,
    LoginSerializer,
    RegistroSerializer,
    UsuarioSerializer,
)


def buscar_username(identificador):
    if "@" not in identificador:
        return identificador
    usuario = CustomUser.objects.filter(email__iexact=identificador.strip()).first()
    return usuario.username if usuario else identificador


class LoginView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = LoginSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)

        usuario = authenticate(
            username=buscar_username(serializer.validated_data["username"]),
            password=serializer.validated_data["password"],
        )
        if usuario is None:
            return Response(
                {"detail": "Usuario, correo o contraseña incorrectos."},
                status=status.HTTP_401_UNAUTHORIZED,
            )

        token = RefreshToken.for_user(usuario)
        return Response(
            {
                "access": str(token.access_token),
                "refresh": str(token),
                "usuario": UsuarioSerializer(usuario).data,
            }
        )


class RegistroView(APIView):
    permission_classes = [AllowAny]

    def post(self, request):
        serializer = RegistroSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        serializer.save()
        return Response(serializer.data, status=status.HTTP_201_CREATED)


class PerfilView(APIView):
    permission_classes = [IsAuthenticated]

    def get(self, request):
        serializer = UsuarioSerializer(request.user)
        return Response(serializer.data)


class CambiarPasswordView(APIView):
    permission_classes = [IsAuthenticated]

    def post(self, request):
        serializer = CambiarPasswordSerializer(data=request.data, context={"request": request})
        serializer.is_valid(raise_exception=True)

        request.user.set_password(serializer.validated_data["password_nueva"])
        request.user.save()
        return Response({"detail": "Contraseña actualizada correctamente."})
