import django.db.models.deletion
from django.conf import settings
from django.db import migrations, models


class Migration(migrations.Migration):

    dependencies = [
        ("reportes", "0001_initial"),
        migrations.swappable_dependency(settings.AUTH_USER_MODEL),
    ]

    operations = [
        migrations.RenameField(
            model_name="reporte",
            old_name="longintud",
            new_name="longitud",
        ),
        migrations.AlterField(
            model_name="reporte",
            name="ciudadano",
            field=models.ForeignKey(
                on_delete=django.db.models.deletion.PROTECT,
                related_name="reportes",
                to=settings.AUTH_USER_MODEL,
            ),
        ),
        migrations.AlterField(
            model_name="seguimiento",
            name="usuario",
            field=models.ForeignKey(
                on_delete=django.db.models.deletion.PROTECT,
                to=settings.AUTH_USER_MODEL,
            ),
        ),
        migrations.AlterField(
            model_name="categoria",
            name="descripcion",
            field=models.CharField(blank=True, default="", max_length=200),
            preserve_default=False,
        ),
        migrations.AlterField(
            model_name="seguimiento",
            name="comentario",
            field=models.CharField(blank=True, default="", max_length=300),
            preserve_default=False,
        ),
    ]
